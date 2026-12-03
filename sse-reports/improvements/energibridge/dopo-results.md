# Risultati EnergiBridge - serie dopo

Valori ottenuti dalle cinque ripetizioni `dopo-r01` fino a `dopo-r05`. La finestra energetica è allineata alla prima e ultima richiesta JMeter di ciascuna esecuzione.

## Riepilogo principale

| Scenario | Package J/rich. mediana | Package J/rich. media | Package J/rich. deviazione | PP0 J/rich. mediana | Potenza package media (W) | CPU usage medio (%) | CPU usage picco (%) | Frequenza media (MHz) | Memoria media (GB) | Memoria picco (GB) | Tempo medio (ms) | P95 (ms) | Errori |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Elenco aste attive | 0.123570 | 0.125134 | 0.005503 | 0.102117 | 18.270 | 20.41 | 92.62 | 2803.0 | 8.257 | 8.401 | 6.6 | 8.0 | 0 |
| Elenco rivendite attive | 0.032063 | 0.032084 | 0.000186 | 0.026919 | 18.152 | 22.11 | 92.22 | 2803.0 | 8.177 | 8.419 | 1.7 | 2.0 | 0 |
| Dettaglio asta | 0.597710 | 0.595625 | 0.099120 | 0.494748 | 17.494 | 26.26 | 84.05 | 2803.0 | 8.288 | 8.390 | 33.7 | 49.0 | 0 |

## File generati

- `dopo-runs.csv`: dettaglio delle 15 esecuzioni.
- `dopo-summary.csv`: statistiche aggregate delle cinque ripetizioni per scenario.
- `dopo-results.json`: dati completi in formato leggibile dalle applicazioni.
