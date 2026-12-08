# Lekce 09 – blokující načtení na main-safe korutinu (cvičení 9.1)

Emulátor API 36, 8. 12. 2026. `HistorieZdroj.tydenniHistorie()` je `suspend` a své tělo s `Thread.sleep(2000)`
obaluje do `withContext(ioDispatcher)`; dispatcher dodává Hilt přes `@Named("io")` z `DispatcherModul`.
`HistorieViewModel` chytá `CancellationException` jako první a posílá ji dál, `nacitaSe` se vypne v obou cestách.

## Důkaz, že UI neztuhne

Logcat s filtrem `tag:Vlakna`:

```
nactiHistorii před voláním: main
tydenniHistorie začátek: DefaultDispatcher-worker-2
tydenniHistorie konec: DefaultDispatcher-worker-2
nactiHistorii po volání: main
```

Dvě sekundy čekání proběhly na vlákně z poolu `Dispatchers.IO`, hlavní vlákno bylo volné. Snímek pořízený
0,4 s po klepnutí (a po pokusu o posun seznamu) ukazuje animovaný indikátor a zašedlé tlačítko, tedy UI během
načítání kreslilo. V Logcatu není žádné `ANR` ani `Skipped … frames`. Seznam má jen tři města, takže se na
emulátoru nedá výrazně posunout; že ho jde ovládat, dokládá právě běžící kreslení.

| Načítání | Chyba (1 ze 4 pokusů) | Úspěch |
|---|---|---|
| ![](lekce-09-historie-nacitani.png) | ![](lekce-09-historie-chyba.png) | sedm hodnot, např. `-4,5 °C · 5,5 °C · 16,8 °C · 10,3 °C · -1,4 °C · 0,4 °C · 5,3 °C` |
