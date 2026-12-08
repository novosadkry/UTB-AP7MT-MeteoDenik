# Lekce 09 – periodická aktualizace přes CoroutineWorker (cvičení 9.2)

Emulátor API 36, 8. 12. 2026. `HistorieWorker` je `@HiltWorker` s `@AssistedInject`, `HistorieZdroj` mu dodá Hilt.
Vstupem je název města (`inputData`), výstupem počet dnů; při výjimce vrací `Result.retry()` do `runAttemptCount < 3`,
pak `Result.failure()`. `Planovac.naplanujHistorii()` ho plánuje jako unikátní periodickou úlohu
`historie-aktualizace` (15 minut, `ExistingPeriodicWorkPolicy.UPDATE`, `NetworkType.CONNECTED`,
`setRequiresBatteryNotLow(true)`, značka `meteo`, exponenciální backoff od 30 s). Naplánování volá UI přes
`LocalContext.current`, stav úlohy čte composable z `WorkManager.getWorkInfosForUniqueWorkFlow(…)`.

Snímky z Background Task Inspectoru doplnit ručně v Android Studiu. Stejné údaje ukazuje `dumpsys jobscheduler`:

```
Required constraints: BATTERY_NOT_LOW TIMING_DELAY CONNECTIVITY FLEXIBILITY
Unsatisfied constraints: TIMING_DELAY
```

Úloha tedy čeká ve stavu ENQUEUED jen na interval; podmínky na síť a baterii jsou splněné.

## Běh úlohy

Vynucené spuštění přes `cmd jobscheduler run -f` WorkManager u periodické úlohy odložil
(`Delaying execution for …HistorieWorker because it is being executed before schedule`), proto jsem počkal na
naplánovaný běh. Logcat:

```
D WM-WorkerWrapper: Starting work for cz.utb.meteodenik.prace.HistorieWorker
I HistorieWorker: Historie pro Zlín stažena: 7 dnů (pokus 1)
I WM-WorkerWrapper: Worker result SUCCESS for Work [ … tags={ cz.utb.meteodenik.prace.HistorieWorker, meteo } ]
```

| Během běhu | Po doběhnutí |
|---|---|
| ![Stav úlohy: RUNNING](lekce-09-worker-running.png) | ![Stav úlohy: ENQUEUED](lekce-09-worker-enqueued.png) |
