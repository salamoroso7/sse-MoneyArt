# Risultati EnergiBridge - serie prima

Valori ottenuti dalle cinque ripetizioni `prima-r01` fino a `prima-r05`. La finestra energetica è allineata alla prima e ultima richiesta JMeter di ciascuna esecuzione.

## Riepilogo principale

| Scenario | Package J/rich. mediana | Package J/rich. media | Package J/rich. deviazione | PP0 J/rich. mediana | Potenza package media (W) | CPU usage medio (%) | CPU usage picco (%) | Frequenza media (MHz) | Memoria media (GB) | Memoria picco (GB) | Tempo medio (ms) | P95 (ms) | Errori |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Elenco aste attive | 27.865145 | 28.740485 | 2.470351 | 23.322168 | 15.339 | 21.24 | 98.82 | 2803.0 | 9.045 | 9.134 | 1837.2 | 1936.0 | 0 |
| Elenco rivendite attive | 8.703701 | 9.445830 | 1.573243 | 6.131429 | 7.915 | 18.79 | 99.40 | 2803.0 | 9.110 | 9.169 | 1115.2 | 1236.0 | 0 |
| Dettaglio asta | 0.433798 | 0.437726 | 0.024344 | 0.352491 | 15.127 | 20.93 | 74.11 | 2803.0 | 9.186 | 9.293 | 27.8 | 33.0 | 0 |

## File generati

- `prima-runs.csv`: dettaglio delle 15 esecuzioni.
- `prima-summary.csv`: statistiche aggregate delle cinque ripetizioni per scenario.
- `prima-results.json`: dati completi in formato leggibile dalle applicazioni.
