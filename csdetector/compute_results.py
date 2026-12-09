import os
import pandas as pd

# 1. Configurazione: autore da escludere (PM) e mappa degli alias
PM_EMAIL = "55916871+luigi-bozzoli@users.noreply.github.com"

ALIAS_MAP = {
    "64324979+alfcan@users.noreply.github.com": "alfycan@gmail.com",
    "michaeldesantis98@gmail.com": "michaeldesantis1998@gmail.com",
    "63303412+xdaryamo@users.noreply.github.com": "mr.dario.mazza@gmail.com",
}

# ==============================================================================
# 2. PERCORSI DI INPUT E OUTPUT (modifica qui se sposti lo script)
# ==============================================================================
ROOT_INPUT_DIR = "C:/master_degree_projects/sustainable/sse-MoneyArt/sse-reports/baseline/csdetector"         # Dove si trova results_0.csv
METRICS_INPUT_DIR = os.path.join(ROOT_INPUT_DIR, "metrics")  # Dove si trovano gli altri CSV

OUTPUT_DIR = "C:/master_degree_projects/sustainable/sse-MoneyArt/sse-reports/baseline/csdetector_cleaned"   # Cartella di output
METRICS_OUTPUT_DIR = os.path.join(OUTPUT_DIR, "metrics")   # Sottocartella di output
# ==============================================================================

os.makedirs(METRICS_OUTPUT_DIR, exist_ok=True)


def normalize_and_filter(df: pd.DataFrame, author_col: str = "Author") -> pd.DataFrame:
    """Rimuove il PM e sostituisce gli alias con gli indirizzi email principali."""
    df = df[df[author_col] != PM_EMAIL].copy()
    df[author_col] = df[author_col].replace(ALIAS_MAP)
    return df


# --- 1. commitsPerAuthor_0.csv (da csdetector/metrics/) ---
commits_df = pd.read_csv(os.path.join(METRICS_INPUT_DIR, "commitsPerAuthor_0.csv"))
commits_clean = (
    normalize_and_filter(commits_df)
    .groupby("Author", as_index=False)["Commit Count"]
    .sum()
    .sort_values(by="Commit Count", ascending=False)
)
commits_clean.to_csv(os.path.join(METRICS_OUTPUT_DIR, "commitsPerAuthor_0.csv"), index=False)

# --- 2. authorDaysOnProject_0.csv (da csdetector/metrics/) ---
days_df = pd.read_csv(os.path.join(METRICS_INPUT_DIR, "authorDaysOnProject_0.csv"))
days_clean = (
    normalize_and_filter(days_df)
    .groupby("Author", as_index=False)["# of Days"]
    .max()
    .sort_values(by="# of Days", ascending=False)
)
days_clean.to_csv(os.path.join(METRICS_OUTPUT_DIR, "authorDaysOnProject_0.csv"), index=False)

# --- 3. commitCentrality_centrality_0.csv (da csdetector/metrics/) ---
cent_df = pd.read_csv(os.path.join(METRICS_INPUT_DIR, "commitCentrality_centrality_0.csv"))
cent_clean = (
    normalize_and_filter(cent_df)
    .groupby("Author", as_index=False)[["Closeness", "Betweenness", "Centrality"]]
    .mean()
)
cent_clean.to_csv(os.path.join(METRICS_OUTPUT_DIR, "commitCentrality_centrality_0.csv"), index=False)

# --- 4. commitCentrality_community_0.csv e timezones_0.csv (da csdetector/metrics/) ---
total_authors = len(commits_clean)
total_commits = int(commits_clean["Commit Count"].sum())

comm_df = pd.read_csv(os.path.join(METRICS_INPUT_DIR, "commitCentrality_community_0.csv"))
comm_df["Author Count"] = total_authors
comm_df["Item Count"] = total_commits
comm_df.to_csv(os.path.join(METRICS_OUTPUT_DIR, "commitCentrality_community_0.csv"), index=False)

tz_df = pd.read_csv(os.path.join(METRICS_INPUT_DIR, "timezones_0.csv"))
tz_df["Author Count"] = total_authors
tz_df["Commit Count"] = total_commits
tz_df.to_csv(os.path.join(METRICS_OUTPUT_DIR, "timezones_0.csv"), index=False)

# --- 5. Copia dei file vuoti invariati (da csdetector/metrics/) ---
for empty_file in [
    "issuesAndPRsCentrality_centrality_0.csv",
    "issuesAndPRsCentrality_community_0.csv",
    "tags_0.csv",
]:
    pd.read_csv(os.path.join(METRICS_INPUT_DIR, empty_file)).to_csv(
        os.path.join(METRICS_OUTPUT_DIR, empty_file), index=False
    )

# --- 6. Ricalcolo delle metriche aggregate in results_0.csv (da csdetector/) ---
res_df = pd.read_csv(
    os.path.join(ROOT_INPUT_DIR, "results_0.csv"), header=None, names=["Metric", "Value"]
)
metrics = dict(zip(res_df["Metric"], res_df["Value"]))

metrics["CommitCount"] = total_commits
metrics["AuthorCount"] = total_authors

metrics["SponsoredAuthorCount"] = 0
metrics["PercentageSponsoredAuthors"] = 0.0
metrics["SponsoredTFC"] = 0.0

metrics["AuthorActiveDays_count"] = total_authors
metrics["AuthorActiveDays_mean"] = float(days_clean["# of Days"].mean())
metrics["AuthorActiveDays_stdev"] = float(days_clean["# of Days"].std(ddof=1))

metrics["AuthorCommitCount_count"] = total_authors
metrics["AuthorCommitCount_mean"] = float(commits_clean["Commit Count"].mean())
metrics["AuthorCommitCount_stdev"] = float(commits_clean["Commit Count"].std(ddof=1))

metrics["TimezoneAuthorCount_mean"] = total_authors
metrics["TimezoneCommitCount_mean"] = total_commits
metrics["commitCentrality_NumberHighCentralityAuthors"] = total_authors
metrics["commitCentrality_Closeness_count"] = total_authors
metrics["commitCentrality_Betweenness_count"] = total_authors
metrics["commitCentrality_Centrality_count"] = total_authors
metrics["commitCentrality_CommunityAuthorCount_mean"] = total_authors
metrics["commitCentrality_CommunityAuthorItemCount_mean"] = total_commits

pd.DataFrame(list(metrics.items())).to_csv(
    os.path.join(OUTPUT_DIR, "results_0.csv"), index=False, header=False
)

print(f"Pulizia completata! File salvati in '{OUTPUT_DIR}/': {total_authors} sviluppatori, {total_commits} commit.")