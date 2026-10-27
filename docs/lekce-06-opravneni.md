# Lekce 06 – žádost o polohu

Emulátor Medium_Phone_API_36.0 (Android 16, API 36, Google Play). Mezi pokusy reset přes
`adb shell pm clear-permission-flags cz.utb.meteodenik android.permission.ACCESS_COARSE_LOCATION user-set user-fixed`.

| Stav | Co uživatel udělal | Co je na obrazovce | Screenshot |
|---|---|---|---|
| NEZNAMY | první klik na Zjistit polohu | systémový dialog (While using the app / Only this time / Don't allow) | ![](lekce-06-opravneni-1-neznamy.png) |
| ODMITNUTO | Don't allow 1×, pak znovu Zjistit polohu | moje vysvětlení s tlačítkem Pokračovat, systémový dialog až po něm | ![](lekce-06-opravneni-2-odmitnuto.png) |
| ODMITNUTO_NATRVALO | po vysvětlení Don't allow 2× | text, že bez oprávnění jde vybrat město ručně, a tlačítko Otevřít nastavení; žádný další dialog | ![](lekce-06-opravneni-3-natrvalo.png) |
| UDELENO | While using the app, nebo povolení v Nastavení a návrat Zpět | Poloha je povolena a pod tím souřadnice, nebo text, že poloha zatím není známá | ![](lekce-06-opravneni-4-udeleno.png) |

Na screenshotu UDELENO je text o neznámé poloze: emulátor nemá síťového poskytovatele polohy
(`NETWORK_PROVIDER` vrací `null` i po `adb emu geo fix` a otevření Map), takže se ukázala větev pro `null`.

Trvalé zamítnutí se vyhodnocuje až v callbacku spouštěče: `shouldShowRequestPermissionRationale` vrací
`false` jak před první žádostí, tak po trvalém zamítnutí, takže při startu nejde tyto dva stavy rozlišit.
Až po odpovědi na dialog víme, že `false` znamená „už se nezeptá“.

## Proč ACCESS_COARSE_LOCATION a ne ACCESS_FINE_LOCATION

Podle [dokumentace o přesnosti polohy](https://developer.android.com/develop/sensors-and-location/location/permissions#accuracy)
dává přibližná poloha odhad s přesností zhruba 3 km², přesná obvykle do 50 m. MeteoDeník z polohy jen
vybírá město, pro které ukáže počasí, a na to 3 km² stačí. Přesnou polohu by uživatel musel svěřit
zbytečně a žádost o ni by zvyšovala šanci, že oprávnění odmítne.
