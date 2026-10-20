# Lekce 05 – tabulka životního cyklu

Emulátor Medium_Phone_API_36.0 (Android 16, API 36), filtr Logcatu `tag:Cyklus`, aplikace spouštěná klepnutím na ikonu v launcheru.

| Scénář | Můj předpoklad | Skutečnost z Logcatu | Proč se to liší |
|---|---|---|---|
| 1. Start aplikace z ikony | onCreate -> onStart -> onResume, Bundle bude null | onCreate (savedInstanceState = null) -> onStart -> onResume | Neliší se. Aplikace startuje poprvé, takže není žádný uložený stav a Bundle je null. |
| 2. Rotace displeje | onPause -> onResume, aktivita se jen překreslí | onPause -> onStop -> onDestroy (isFinishing = false) -> onCreate (savedInstanceState = Bundle[…]) -> onStart -> onResume | Tady jsem se spletl. Myslel jsem, že se aktivita jen přizpůsobí, ale při změně konfigurace ji systém celou zničí a vytvoří znovu. isFinishing = false znamená, že ji ukončil systém, ne uživatel. Stav si předtím uloží, proto nové onCreate dostane Bundle místo null. |
| 3. Stisk Home | onPause -> onStop | onPause -> onStop | Neliší se. Aplikace není vidět, ale pořád běží, takže onDestroy nepřijde. |
| 4. Návrat do aplikace | onRestart -> onStart -> onResume | onRestart -> onStart -> onResume | Neliší se. Aktivita byla jen zastavená (scénář 3), takže se volá onRestart a ne onCreate. |
| 5. Stisk Zpět na MainActivity | onPause -> onStop -> onDestroy | onPause -> onStop | Čekal jsem onDestroy, protože Zpět by měl aktivitu ukončit. Od Androidu 12 ale systém hlavní aktivitu spuštěnou z launcheru po Zpět neukončí, jen přesune task na pozadí. Když jsem aplikaci spustil přes `adb shell monkey` nebo `am start`, onDestroy (isFinishing = true) opravdu přišlo, takže výjimka platí jen při spuštění z ikony. |
| 6. adb shell am kill na pozadí + návrat | onDestroy a pak po návratu znovu onCreate -> onStart -> onResume | žádné onDestroy, nový proces (PID 5286 -> 5510); onCreate (savedInstanceState = Bundle[…]) -> onStart -> onResume | onDestroy jsem čekal, ale nepřišlo. Proces se zabil celý, takže už nebylo co by onDestroy zavolalo. Překvapilo mě, že onCreate dostalo Bundle – uložený stav drží systém mimo proces. Co bylo jen v proměnných staré instance, se ztratilo. |
