import argparse
import csv
import json
import statistics
from pathlib import Path


SCENARIOS = (
    ("auctions-list", "Elenco aste attive"),
    ("resales-list", "Elenco rivendite attive"),
    ("auction-detail", "Dettaglio asta"),
)


def percentile(values, percentage):
    if not values:
        return 0.0
    ordered = sorted(values)
    index = max(0, (len(ordered) * percentage + 99) // 100 - 1)
    return float(ordered[index])


def read_jtl(path):
    with path.open("r", encoding="utf-8-sig", newline="") as handle:
        rows = list(csv.DictReader(handle))

    if not rows:
        raise ValueError(f"JTL vuoto: {path}")

    timestamps = [int(float(row["timeStamp"])) for row in rows]
    elapsed = [float(row["elapsed"]) for row in rows]
    successful = sum(row["success"].strip().lower() == "true" for row in rows)
    errors = len(rows) - successful
    response_sizes = [float(row["bytes"]) for row in rows if row["bytes"]]

    return {
        "request_count": len(rows),
        "successful_requests": successful,
        "error_count": errors,
        "mean_response_time_ms": statistics.fmean(elapsed),
        "p95_response_time_ms": percentile(elapsed, 95),
        "mean_response_size_bytes": statistics.fmean(response_sizes) if response_sizes else 0.0,
        "window_start_ms": min(timestamps),
        "window_end_ms": max(timestamps),
    }


def read_energibridge(path, window_start, window_end):
    with path.open("r", encoding="utf-8-sig", newline="") as handle:
        reader = csv.DictReader(handle)
        reader.fieldnames = [name.strip() for name in reader.fieldnames]
        rows = []
        for row in reader:
            cleaned = {(key or "").strip(): value for key, value in row.items()}
            try:
                time_ms = int(float(cleaned["Time"]))
            except (KeyError, ValueError):
                continue
            if window_start <= time_ms <= window_end:
                rows.append(cleaned)

    if len(rows) < 2:
        raise ValueError(
            f"Non ci sono almeno due campioni EnergiBridge nella finestra JMeter: {path}"
        )

    def values(column):
        return [float(row[column]) for row in rows if row.get(column) not in (None, "")]

    package_values = values("PACKAGE_ENERGY (J)")
    pp0_values = values("PP0_ENERGY (J)")
    if not package_values or not pp0_values:
        raise ValueError(f"Mancano valori energetici nel CSV: {path}")

    package_energy = package_values[-1] - package_values[0]
    pp0_energy = pp0_values[-1] - pp0_values[0]

    time_values = [int(float(row["Time"])) for row in rows]
    duration_seconds = max((time_values[-1] - time_values[0]) / 1000.0, 0.001)
    average_package_power = package_energy / duration_seconds

    sample_powers = []
    for previous, current in zip(rows, rows[1:]):
        elapsed_ms = int(float(current["Time"])) - int(float(previous["Time"]))
        previous_package = float(previous["PACKAGE_ENERGY (J)"])
        current_package = float(current["PACKAGE_ENERGY (J)"])
        if elapsed_ms > 0:
            sample_powers.append((current_package - previous_package) * 1000.0 / elapsed_ms)

    cpu_usage_columns = sorted(
        (name for name in rows[0] if name.startswith("CPU_USAGE_")),
        key=lambda name: int(name.rsplit("_", 1)[1]),
    )
    cpu_frequency_columns = sorted(
        (name for name in rows[0] if name.startswith("CPU_FREQUENCY_")),
        key=lambda name: int(name.rsplit("_", 1)[1]),
    )

    cpu_usage_values = [
        float(row[column])
        for row in rows
        for column in cpu_usage_columns
        if row.get(column) not in (None, "")
    ]
    cpu_frequency_values = [
        float(row[column])
        for row in rows
        for column in cpu_frequency_columns
        if row.get(column) not in (None, "")
    ]
    memory_values = values("USED_MEMORY")

    return {
        "package_energy_j": package_energy,
        "pp0_energy_j": pp0_energy,
        "average_package_power_w": average_package_power,
        "peak_package_power_w": max(sample_powers, default=0.0),
        "average_cpu_usage_pct": statistics.fmean(cpu_usage_values) if cpu_usage_values else 0.0,
        "peak_cpu_usage_pct": max(cpu_usage_values, default=0.0),
        "average_cpu_frequency_mhz": (
            statistics.fmean(cpu_frequency_values) if cpu_frequency_values else 0.0
        ),
        "peak_cpu_frequency_mhz": max(cpu_frequency_values, default=0.0),
        "average_memory_used_gb": (
            statistics.fmean(memory_values) / (1024**3) if memory_values else 0.0
        ),
        "peak_memory_used_gb": (
            max(memory_values) / (1024**3) if memory_values else 0.0
        ),
        "window_duration_seconds": duration_seconds,
        "energibridge_sample_count": len(rows),
    }


def aggregate_runs(runs):
    numeric_fields = [
        "request_count",
        "successful_requests",
        "error_count",
        "mean_response_time_ms",
        "p95_response_time_ms",
        "mean_response_size_bytes",
        "package_energy_j",
        "pp0_energy_j",
        "average_package_power_w",
        "peak_package_power_w",
        "average_cpu_usage_pct",
        "peak_cpu_usage_pct",
        "average_cpu_frequency_mhz",
        "peak_cpu_frequency_mhz",
        "average_memory_used_gb",
        "peak_memory_used_gb",
        "package_energy_j_per_success",
        "pp0_energy_j_per_success",
    ]

    result = {}
    for field in numeric_fields:
        values = [float(run[field]) for run in runs]
        result[f"{field}_median"] = statistics.median(values)
        result[f"{field}_mean"] = statistics.fmean(values)
        result[f"{field}_stddev"] = statistics.stdev(values) if len(values) > 1 else 0.0
    return result


def markdown_table(rows, headers):
    lines = [
        "| " + " | ".join(headers) + " |",
        "| " + " | ".join("---" for _ in headers) + " |",
    ]
    for row in rows:
        lines.append("| " + " | ".join(row) + " |")
    return "\n".join(lines)


def main():
    parser = argparse.ArgumentParser(
        description="Combina i risultati EnergiBridge/JMeter di una serie di run."
    )
    parser.add_argument(
        "--repo",
        type=Path,
        default=Path(__file__).resolve().parents[1],
        help="Root del repository",
    )
    parser.add_argument(
        "--output",
        type=Path,
        default=None,
        help="Cartella di output (default: sse-reports/baseline/energibridge)",
    )
    parser.add_argument(
        "--runs-root",
        type=Path,
        default=None,
        help="Cartella contenente le cartelle delle run (default: energibridge/results)",
    )
    parser.add_argument(
        "--run-prefix",
        default="prima",
        help="Prefisso dei nomi delle run, ad esempio prima per prima-r01 (default: prima)",
    )
    parser.add_argument(
        "--series",
        default=None,
        help="Nome della serie usato nei file generati (default: uguale a --run-prefix)",
    )
    args = parser.parse_args()

    repo = args.repo.resolve()
    output_arg = args.output or Path("sse-reports/baseline/energibridge")
    runs_root_arg = args.runs_root or Path("energibridge/results")
    output = (output_arg if output_arg.is_absolute() else repo / output_arg).resolve()
    runs_root = (
        runs_root_arg if runs_root_arg.is_absolute() else repo / runs_root_arg
    ).resolve()
    series = args.series or args.run_prefix
    output.mkdir(parents=True, exist_ok=True)

    runs = []
    for run_name in (f"{args.run_prefix}-r{index:02d}" for index in range(1, 6)):
        for scenario_id, scenario_name in SCENARIOS:
            scenario_dir = runs_root / run_name / scenario_id
            jtl_path = scenario_dir / "jmeter.jtl"
            csv_path = scenario_dir / "energibridge.csv"
            if not jtl_path.is_file() or not csv_path.is_file():
                raise FileNotFoundError(f"Risultati mancanti in: {scenario_dir}")

            jmeter = read_jtl(jtl_path)
            energy = read_energibridge(
                csv_path,
                jmeter["window_start_ms"],
                jmeter["window_end_ms"],
            )

            successful = jmeter["successful_requests"]
            run = {
                "run": run_name,
                "scenario": scenario_id,
                "scenario_name": scenario_name,
                **jmeter,
                **energy,
                "package_energy_j_per_success": (
                    energy["package_energy_j"] / successful if successful else 0.0
                ),
                "pp0_energy_j_per_success": (
                    energy["pp0_energy_j"] / successful if successful else 0.0
                ),
            }
            runs.append(run)

    runs_filename = f"{series}-runs.csv"
    summary_filename = f"{series}-summary.csv"
    results_filename = f"{series}-results.json"
    report_filename = f"{series}-results.md"

    run_fields = [
        "run",
        "scenario",
        "request_count",
        "successful_requests",
        "error_count",
        "mean_response_time_ms",
        "p95_response_time_ms",
        "mean_response_size_bytes",
        "window_duration_seconds",
        "energibridge_sample_count",
        "package_energy_j",
        "package_energy_j_per_success",
        "pp0_energy_j",
        "pp0_energy_j_per_success",
        "average_package_power_w",
        "peak_package_power_w",
        "average_cpu_usage_pct",
        "peak_cpu_usage_pct",
        "average_cpu_frequency_mhz",
        "peak_cpu_frequency_mhz",
        "average_memory_used_gb",
        "peak_memory_used_gb",
    ]
    with (output / runs_filename).open("w", encoding="utf-8", newline="") as handle:
        writer = csv.DictWriter(handle, fieldnames=run_fields, extrasaction="ignore")
        writer.writeheader()
        writer.writerows(runs)

    summary = []
    for scenario_id, scenario_name in SCENARIOS:
        scenario_runs = [run for run in runs if run["scenario"] == scenario_id]
        aggregated = aggregate_runs(scenario_runs)
        summary.append(
            {
                "scenario": scenario_id,
                "scenario_name": scenario_name,
                "run_count": len(scenario_runs),
                **aggregated,
            }
        )

    summary_fields = list(summary[0].keys())
    with (output / summary_filename).open("w", encoding="utf-8", newline="") as handle:
        writer = csv.DictWriter(handle, fieldnames=summary_fields)
        writer.writeheader()
        writer.writerows(summary)

    with (output / results_filename).open("w", encoding="utf-8") as handle:
        json.dump(
            {
                "series": series,
                "runs": runs,
                "summary": summary,
            },
            handle,
            indent=2,
            ensure_ascii=False,
        )

    report_rows = []
    for item in summary:
        report_rows.append(
            [
                item["scenario_name"],
                f'{item["package_energy_j_per_success_median"]:.6f}',
                f'{item["package_energy_j_per_success_mean"]:.6f}',
                f'{item["package_energy_j_per_success_stddev"]:.6f}',
                f'{item["pp0_energy_j_per_success_median"]:.6f}',
                f'{item["average_package_power_w_median"]:.3f}',
                f'{item["average_cpu_usage_pct_median"]:.2f}',
                f'{item["peak_cpu_usage_pct_median"]:.2f}',
                f'{item["average_cpu_frequency_mhz_median"]:.1f}',
                f'{item["average_memory_used_gb_median"]:.3f}',
                f'{item["peak_memory_used_gb_median"]:.3f}',
                f'{item["mean_response_time_ms_median"]:.1f}',
                f'{item["p95_response_time_ms_median"]:.1f}',
                f'{item["error_count_median"]:.0f}',
            ]
        )

    report = (
        f"# Risultati EnergiBridge - serie {series}\n\n"
        f"Valori ottenuti dalle cinque ripetizioni `{args.run_prefix}-r01` fino a "
        f"`{args.run_prefix}-r05`. "
        "La finestra energetica è allineata alla prima e ultima richiesta JMeter "
        "di ciascuna esecuzione.\n\n"
        "## Riepilogo principale\n\n"
        + markdown_table(
            report_rows,
            [
                "Scenario",
                "Package J/rich. mediana",
                "Package J/rich. media",
                "Package J/rich. deviazione",
                "PP0 J/rich. mediana",
                "Potenza package media (W)",
                "CPU usage medio (%)",
                "CPU usage picco (%)",
                "Frequenza media (MHz)",
                "Memoria media (GB)",
                "Memoria picco (GB)",
                "Tempo medio (ms)",
                "P95 (ms)",
                "Errori",
            ],
        )
        + "\n\n## File generati\n\n"
        f"- `{runs_filename}`: dettaglio delle 15 esecuzioni.\n"
        f"- `{summary_filename}`: statistiche aggregate delle cinque ripetizioni per scenario.\n"
        f"- `{results_filename}`: dati completi in formato leggibile dalle applicazioni.\n"
    )
    (output / report_filename).write_text(report, encoding="utf-8")

    print(f"Elaborate {len(runs)} esecuzioni.")
    print(f"Risultati salvati in: {output}")


if __name__ == "__main__":
    main()
