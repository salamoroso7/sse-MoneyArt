# Risultati EnergiBridge - serie dopo

Valori ottenuti dalle cinque ripetizioni `dopo-r01` fino a `dopo-r05`. La finestra energetica è allineata alla prima e ultima richiesta JMeter di ciascuna esecuzione.

## Riepilogo principale

| Scenario | Package J/rich. mediana | Package J/rich. media | Package J/rich. deviazione | PP0 J/rich. mediana | Potenza package media (W) | CPU usage medio (%) | CPU usage picco (%) | Frequenza media (MHz) | Memoria media (GB) | Memoria picco (GB) | Tempo medio (ms) | P95 (ms) | Errori |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Elenco aste attive | 0.125300 | 0.126559 | 0.002959 | 0.105509 | 18.846 | 20.50 | 89.51 | 2803.0 | 7.999 | 8.147 | 6.5 | 8.0 | 0 |
| Elenco rivendite attive | 0.039219 | 0.039382 | 0.000466 | 0.033190 | 18.912 | 22.17 | 84.77 | 2803.0 | 7.975 | 8.161 | 2.0 | 3.0 | 0 |
| Dettaglio asta | 0.453176 | 0.452615 | 0.012978 | 0.369202 | 14.924 | 20.30 | 74.96 | 2803.0 | 8.028 | 8.132 | 30.2 | 35.0 | 0 |

## File generati

- `dopo-runs.csv`: dettaglio delle 15 esecuzioni.
- `dopo-summary.csv`: statistiche aggregate delle cinque ripetizioni per scenario.
- `dopo-results.json`: dati completi in formato leggibile dalle applicazioni.
