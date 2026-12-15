# Bezpečnostní audit MeteoDeníku

Stav po lekcích 03–13, 15. 12. 2026. Kontrolní seznam třinácti bodů z lekce 13 (koncept 5). Kontroly: `git grep`
a `git log -p --all`, sloučený manifest release varianty
(`app/build/intermediates/merged_manifest/release/processReleaseMainManifest/AndroidManifest.xml`), hledání v kódu,
`./gradlew :app:lintDebug` a rozbalené release APK.

| # | Bod | Nález | Závažnost | Oprava | Stav |
|---|---|---|---|---|---|
| 1 | Tajemství v kódu | `git grep -i -E "api[_-]?key\|secret\|password\|token\|Bearer "` nic nenajde. Open-Meteo klíč nepotřebuje. Smyšlený klíč z cvičení 13.2 je jen v `local.properties` (ignorovaný, v historii nikdy nebyl), v kódu se na něj odkazuje výhradně `BuildConfig.METEO_API_KLIC`; v debug logu OkHttp je hlavička zamaskovaná (`redactHeader`). | N/A | – | prošlo |
| 2 | Tajemství v historii Gitu | `git log -p --all` bez nálezu, `git log -- local.properties` nevypíše nic, `.gitignore` obsahuje `/local.properties`. | N/A | – | prošlo |
| 3 | Exportované komponenty | Release manifest: `MainActivity` exported (LAUNCHER – zamýšlený vstup). `MestaProvider` (`app/src/main/AndroidManifest.xml`) a `FileProvider` jsou `exported="false"`, `file_paths.xml` zpřístupňuje jen `files/export/`. `InitializationProvider` false. Z knihoven exported jen `SystemJobService` (oprávnění `BIND_JOB_SERVICE`, má jen systém) a `DiagnosticsReceiver`, `ProfileInstallReceiver` (oprávnění `DUMP`, jen systém a adb); ostatní služby a přijímače knihoven false. `adb shell content query` na `MestaProvider` skončí `SecurityException … not exported`. | nízká | – | prošlo |
| 4 | Intent redirection | Žádné `getParcelableExtra` ani spouštění intentu z extra hodnoty. Jediná aktivita nepřijímá data z intentů. | N/A | – | netýká se |
| 5 | WebView s JavaScriptem | WebView v projektu není. | N/A | – | netýká se |
| 6 | `addJavascriptInterface` | Není. | N/A | – | netýká se |
| 7 | SQL injekce | Žádné `rawQuery`, `execSQL` ani `@RawQuery`. Room dotazy mají parametry (`:id`). `MestaProvider.query()` parametr `selection` vůbec nepoužívá a id bere přes `ContentUris.parseId`. | N/A | – | prošlo |
| 8 | Osobní údaje a tokeny v logu | `HttpLoggingInterceptor` je jen pod `if (BuildConfig.DEBUG)`. Ale workery logovaly jméno města (`HistorieWorker.kt:25,30`), `VyberObrazku.kt:65` adresu obrázku a v release by zůstaly i ladicí výpisy vláken. | střední | pravidlo R8 `-assumenosideeffects` pro `Log.v/d/i/w` v `app/src/main/keepRules/meteodenik.keep`; ověřeno v release DEX (řetězce „Historie pro“, „Vlakna“, „Bez opr“ před opravou 1 DEX, po opravě 0). WorkManager `inputData` obsahuje jen jméno města a příznak `vynutit`, žádné tajemství. | opraveno (`bac15c6`) |
| 9 | `debuggable` v release | V release manifestu `android:debuggable` není; `run-as cz.utb.meteodenik` na release odpoví `package not debuggable`. | N/A | – | prošlo |
| 10 | Nevalidovaný vstup | Odpověď Open-Meteo: neznámé klíče se ignorují, chybějící pole a špatný čas skončí `NEPLATNA_ODPOVED` (`bezpecneVolani`), neznámý kód počasí `StavPocasi.NEZNAMY`. Název města od uživatele jde jen jako query parametr (Retrofit ho zakóduje), do databáze se ukládá jméno z geokódování. Argument navigace `mestoId` je `Int` a neexistující id dá „Neznámé město“. `MestaProvider.insert()` vyžaduje typované sloupce. Délka názvu ani rozsah teplot se ale nekontrolují. | nízká | omezit délku vstupu a rozsah hodnot | přijaté riziko |
| 11 | Task hijacking | V manifestu není `taskAffinity` ani `allowTaskReparenting`. S `minSdk 26` zůstává na Androidu 8–10 zbytkové riziko (Google doporučuje minSdk 30). | nízká | zvýšit minSdk na 30 | přijaté riziko |
| 12 | Nezabezpečený deep link | Intent filtr s `VIEW` a http/https v projektu není. | N/A | – | netýká se |
| 13 | Zastaralé závislosti | Lint (`GradleDependency`, `NewerVersionAvailable`) hlásil opravné verze lifecycle 2.11.1, navigation 2.10.2, Room 2.8.5, OkHttp 5.5.1, Hilt 2.61; dále větší skoky Kotlin 2.2.10 → 2.5.0, Compose BOM 2026.02.01 → 2026.12.00, WorkManager 2.12.0, DataStore 1.3.0, kotlinx.serialization 1.13.0. | střední | opravné verze aktualizovány a aplikace i release s R8 ověřeny na emulátoru; větší skoky čekají | opraveno částečně (`897a260`), zbytek odloženo |

## Doplňující nálezy

| # | Bod | Nález | Závažnost | Oprava | Stav |
|---|---|---|---|---|---|
| Z1 | Zálohy | `android:allowBackup="true"` ze šablony lekce 03: do zálohy by odešla databáze Room (`meteo.db`), DataStore i exportované CSV. | vysoká | `android:allowBackup="false"` | opraveno (`a19c17a`) |
| Z2 | Sdílené soubory | `file_paths.xml` zpřístupňuje jen `files/export/`, ale `meteodenik.csv` tam po sdílení zůstává ležet. | nízká | soubor po sdílení mazat, nebo ho zapisovat do `cacheDir` | přijaté riziko (záloha je od Z1 vypnutá) |
| Z3 | Lint | Dvě chyby lintu: doslovný znak BOM uprostřed `CsvExport.kt` a čtení řetězce přes `LocalContext` v `TlacitkoExportCsv.kt`. | nízká | escape `﻿`, řetězce přes `stringResource` | opraveno (`d95556c`) |

Mimo seznam je z lekce 13 zapnutý R8 v release (`optimization { enable = true }`) a `network_security_config.xml`
s `cleartextTrafficPermitted="false"`: dočasné `http://` skončí `UnknownServiceException: CLEARTEXT communication … not
permitted by network security policy` a aplikace ukáže chybu, ne pád (`82421f6`).

## Proč to stále není bezpečné (cvičení 13.2)

Smyšlený klíč `demo-neni-to-pravy-klic-1234567890` jsem přesunul do `local.properties` a do aplikace ho přenáší
`buildConfigField` jako `BuildConfig.METEO_API_KLIC`. Tím jsem vyřešil Git: `local.properties` je v `.gitignore`,
`git log --all -- local.properties` nic nevypíše a kdo si repozitář naklonuje, sestaví projekt s prázdným klíčem.
Nevyřešil jsem ale APK: v release APK sestaveném s R8 je klíč pořád čitelný – po rozbalení
`app-release-unsigned.apk` ho `grep -a -o "demo-neni-to-pravy-klic-[0-9]*" classes*.dex` najde v `classes.dex`
jako `demo-neni-to-pravy-klic-1234567890`. Obfuskace nepomůže, protože R8 přejmenovává třídy, metody a pole, ale
řetězcové konstanty nechává beze změny, jinak by aplikace nefungovala. Klíč navíc stejně odejde v hlavičce každého
požadavku, takže ho kdokoli přečte i z provozu na vlastním zařízení. Jediné skutečné řešení je klíč do aplikace
vůbec nedávat: nechat ho na vlastním serveru, který s API mluví za aplikaci, a aplikaci dávat jen krátkodobé tokeny
navázané na uživatele.

## Co bych doplnil v produkci

1. **Server mezi aplikací a daty.** Kdyby MeteoDeník potřeboval placené API s klíčem, klíč by zůstal na vlastním
   serveru a aplikace by volala jen ten.
2. **Přihlašování a synchronizace.** Deník je teď jen v zařízení. Pro sdílení mezi zařízeními by byl potřeba účet
   (Credential Manager, krátkodobé tokeny), ne vlastní ukládání hesel.
3. **Play Integrity API.** Verdikt o neupravené aplikaci a certifikovaném zařízení ověřovaný na serveru; bez serveru
   by to byla jen další podmínka v kódu, kterou útočník přepíše.

## Cvičení 13.6 – pět zranitelností

Kód ze zadání počítá s `PrihlasovaciApi` a `NapovedaActivity`, které MeteoDeník nemá, proto ho do aplikace
nevkládám; opravy jsou uvedené jako kód přímo tady.

1. **Tajemství v kódu.** `ApiKonfigurace.PARTNERSKY_KLIC` je řetězcová konstanta, takže je čitelná v každém APK
   (R8 řetězce nemění) a je v historii Gitu. **Dopad:** kdokoli s APK používá partnerský klíč na náš účet. **Oprava:**
   klíč zneplatnit a vydat nový; nový přes `local.properties` a `buildConfigField` (vyřeší jen Git, viz 13.2),
   skutečně bezpečně jen na vlastním serveru.
2. **Exportovaná komponenta.** `NapovedaActivity` má `exported="true"` bez důvodu. **Dopad:** kterákoli aplikace ji
   spustí s vlastním extra `url` (viz bod 5). **Oprava:** `android:exported="false"`, protože ji spouští jen
   MeteoDeník.
3. **Síťová konfigurace.** `cleartextTrafficPermitted="true"` a důvěra v `<certificates src="user" />`. **Dopad:**
   nešifrovaný provoz čte a mění kdokoli ve stejné Wi-Fi a uživatelem (nebo malwarem s jeho svolením) přidaný
   certifikát umožní odposlech i HTTPS. **Oprava:**
   ```xml
   <base-config cleartextTrafficPermitted="false">
       <trust-anchors>
           <certificates src="system" />
       </trust-anchors>
   </base-config>
   ```
4. **Logování.** `Log.d("Prihlaseni", "Uživatel $email přihlášen, token = $token")` zapíše e-mail a přístupový
   token do Logcatu, ze kterého je vytáhne bug report nebo cokoli s přístupem k logům. **Dopad:** převzetí účtu.
   **Oprava:** řádek smazat (nebo logovat jen „přihlášení proběhlo“) a v release logy odstranit pravidlem R8
   `-assumenosideeffects class android.util.Log { … }`, jak to MeteoDeník dělá v `keepRules/meteodenik.keep`.
5. **WebView.** Zapnutý JavaScript + `addJavascriptInterface(Most(), "AndroidMost")` + URL z intentu. **Dopad:**
   cizí aplikace spustí exportovanou aktivitu se svou stránkou a jejím JavaScriptem zavolá
   `AndroidMost.vratUlozenyToken()` – ukradne token jedním řádkem. **Oprava:**
   ```kotlin
   val web = WebView(this)
   web.settings.javaScriptEnabled = false          // nápověda je statický text
   web.loadUrl("https://meteodenik.example/napoveda") // URL volí aplikace, ne intent
   // žádný addJavascriptInterface; když je komunikace nutná, WebMessagePort
   ```

**Šestý problém navíc:** `android:allowBackup="true"` pošle data aplikace (včetně uloženého tokenu) do zálohy.
Oprava `android:allowBackup="false"`, stejně jako u MeteoDeníku v nálezu Z1.
