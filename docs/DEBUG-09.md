# Lekce 09 – debug: čtyři chyby v jedné obrazovce (cvičení 9.6)

Emulátor API 36, 8. 12. 2026. Rozbitý kód jsem vložil do balíčku `rozbite`, obrazovku dočasně zapojil do navigace
jako destinaci `Rozbite` a „odejít z obrazovky“ znamenalo stisknout Zpět (destinace zmizí ze zásobníku a její
ViewModel zanikne). Opravená verze je v commitu `Cviceni 9.6`, v dalším commitu je balíček smazaný.

| Chyba | Příznak (doslova) | Příčina | Oprava | Ověření |
|---|---|---|---|---|
| A | Pád hned po klepnutí: `FATAL EXCEPTION: main`, `android.os.NetworkOnMainThreadException`, `at cz.utb.meteodenik.rozbite.RozbityViewModel$nactiPredpoved$1.invokeSuspend(RozbityViewModel.kt:25)` | `viewModelScope.launch` běží na `Dispatchers.Main`; korutina sama vlákno nepřepne, takže blokující `URL(…).readText()` šlo na hlavní vlákno | `withContext(Dispatchers.IO) { URL(…).readText() }` a `catch (e: IOException)` s chybou do stavu | po klepnutí se zobrazí začátek JSON `{"latitude":49.19724,…`, žádný pád |
| B | Klepnutí na „B: Ulož“ a hned Zpět; po 10 s přišlo v Logcatu `Hotovo, zapisuji do stavu obrazovky, ktera uz asi neexistuje` | `GlobalScope` nemá vlastníka, korutina přežije zánik ViewModelu a drží na něj odkaz (únik) | `viewModelScope.launch` | stejný postup: po 12 s v Logcatu nic, korutina se zrušila spolu s ViewModelem |
| C | Klepnutí na „C“ a hned Zpět; výpočet doběhl a pak `Nepovedlo se: Job was cancelled` | smyčka `repeat(50_000_000)` se zrušení nikde neptá, takže doběhne celá; obecný `catch (e: Exception)` pak chytil `CancellationException` jako chybu; stav se navíc zapisoval z `Dispatchers.Default` | uvnitř smyčky `ensureActive()` každý milion kroků, `catch (e: CancellationException) { …; throw e }` a zápis stavu až po návratu z `withContext` (na Main) | po Zpět v Logcatu `Výpočet zrušen`, žádné „Nepovedlo se“ |
| D | V Logcatu (filtr `WM-WorkSpec`) dvakrát `Interval duration lesser than minimum allowed value; Changed to 900000`; každé klepnutí přidalo další `PrazdnyWorker` (dva běhy) | interval 1 minuta je pod minimem 15 minut a WorkManager ho tiše zvýší; obyčejné `enqueue()` naplánuje při každém klepnutí novou kopii | interval 15 minut a `enqueueUniquePeriodicWork("prazdny-worker", KEEP, …)` | po dvou klepnutích žádné varování a jen jeden běh `PrazdnyWorker` |

## Dvě opravy chyby B

1. **`viewModelScope`:** práce se zruší spolu s obrazovkou. Hodí se, když výsledek zajímá jen tuto obrazovku.
2. **WorkManager (jednorázová úloha):** práce doběhne i po odchodu z obrazovky nebo po zabití procesu. Hodí se pro
   skutečné uložení dat, které se nesmí ztratit.

Tady je správná první varianta: jediný účinek úlohy je zápis do stavu obrazovky (`vysledek = "uloženo"`), který po
odchodu nikdo neuvidí, takže nemá důvod běžet dál. Kdyby úloha opravdu ukládala data, patřila by do WorkManageru.

## Co u chyby C skončilo a proč škodí obecný catch

Zrušila se korutina (`Job`) spuštěná ve `viewModelScope`, protože ViewModel zanikl. Zrušení je kooperativní:
v korutině se jen nastaví příznak a výjimka `CancellationException` vyletí až v nejbližším bodě pozastavení nebo
kontroly. Smyčka žádný takový bod neměla, a proto výpočet zbytečně doběhl. Obecný `catch (e: Exception)` pak
`CancellationException` zachytil jako běžnou chybu a spolkl ji: zalogoval nesmyslné „Nepovedlo se“ a kdyby za ním
kód pokračoval, běžel by dál pro obrazovku, která už neexistuje.
