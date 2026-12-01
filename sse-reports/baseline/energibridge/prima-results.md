# Risultati EnergiBridge - serie prima

Valori ottenuti dalle cinque ripetizioni `prima-r01` fino a `prima-r05`. La finestra energetica è allineata alla prima e ultima richiesta JMeter di ciascuna esecuzione.

## Riepilogo principale

| Scenario | Package J/rich. mediana | Package J/rich. media | Package J/rich. deviazione | PP0 J/rich. mediana | Potenza package media (W) | CPU usage medio (%) | CPU usage picco (%) | Frequenza media (MHz) | Memoria media (GB) | Memoria picco (GB) | Tempo medio (ms) | P95 (ms) | Errori |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Elenco aste attive | 27.546366 | 27.718275 | 1.354371 | 23.262528 | 15.404 | 20.63 | 93.45 | 2803.0 | 8.162 | 8.251 | 1806.6 | 1911.0 | 0 |
| Elenco rivendite attive | 0.341857 | 0.339215 | 0.004220 | 0.284219 | 16.032 | 20.21 | 70.19 | 2803.0 | 8.233 | 8.369 | 21.2 | 26.0 | 0 |
| Dettaglio asta | 0.489117 | 0.494519 | 0.035453 | 0.406457 | 16.996 | 23.68 | 76.43 | 2803.0 | 8.710 | 8.802 | 28.6 | 35.0 | 0 |

## File generati

- `prima-runs.csv`: dettaglio delle 15 esecuzioni.
- `prima-summary.csv`: statistiche aggregate delle cinque ripetizioni per scenario.
- `prima-results.json`: dati completi in formato leggibile dalle applicazioni.
