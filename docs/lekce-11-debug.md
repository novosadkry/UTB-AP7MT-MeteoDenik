# Lekce 11 – debug: šest chyb v jedné síťové vrstvě

Opravený kód je v commitu `Cviceni 11.6`, soubor `app/src/main/java/cz/utb/meteodenik/rozbite/RozbitaSit.kt`.
Podle zadání je balíček v dalším commitu smazaný. Rozbitý kód neměl žádné UI, proto opravená verze má navíc
`RozbitaObrazovka` se třemi stavy (načítám / teplota / chyba se „Zkusit znovu“), aby šel výsledek ověřit na emulátoru.

| # | Příznak | Příčina | Mechanismus | Oprava |
|---|---|---|---|---|
| 1 | `IllegalArgumentException: Unable to create call adapter for class …RozbitePredpovedDto` hned při prvním volání | `fun aktualniPocasi(…)` v `RozbitaApi` bez `suspend` | Retrofit umí bez dalšího adaptéru vrátit jen `Call<T>` nebo výsledek `suspend` funkce; pro obyčejnou funkci vracející přímo DTO nemá čím volání obalit. | `suspend fun aktualniPocasi(…)` |
| 2 | Po opravě 1 se nepřeloží: `Suspend function … can only be called from a coroutine` | `nacti()` volá API přímo, mimo korutinu | Suspend funkci smí volat jen korutina; dřív volání „fungovalo“ jen proto, že funkce nebyla suspend a běžela by blokujícím způsobem na hlavním vlákně. | `viewModelScope.launch { … }` v `nacti()` |
| 3 | `SerializationException: Serializer for class 'RozbitePredpovedDto' is not found` | DTO třídy bez `@Serializable` | Plugin kotlinx.serialization generuje serializátor jen pro třídy s anotací; konvertor ho za běhu nenajde. | `@Serializable` na všech třech DTO |
| 4 | `UnknownHostException: Unable to resolve host "api.open-meteo.com"` (nebo `SocketException: EPERM`) | V `AndroidManifest.xml` chybí `<uses-permission android:name="android.permission.INTERNET" />` | Bez oprávnění INTERNET systém aplikaci nedovolí otevřít socket ani přeložit jméno, takže výjimka vypadá stejně jako bez připojení. | Doplnit oprávnění do manifestu (v MeteoDeníku už je z lekce 06) |
| 5 | `UnknownServiceException: CLEARTEXT communication … not permitted by network security policy` | `baseUrl("http://api.open-meteo.com/")` | Od API 28 Android nešifrovaný HTTP provoz ve výchozím stavu blokuje. | `https://` |
| 6 | `JsonDecodingException: … Encountered an unknown key 'longitude'` | `Json.asConverterFactory(…)` s výchozí konfigurací | Výchozí `Json` má `ignoreUnknownKeys = false`, takže každý klíč, který DTO nezná, shodí převod. | `Json { ignoreUnknownKeys = true }` a předat tuto instanci |
| 7 | Bez hlášky: po odchodu z obrazovky během načítání se v Logcatu objeví dokončený požadavek | `catch (e: Exception)` v `nacti()` | `Exception` chytí i `CancellationException`, kterou se korutina ruší; zrušení se spolkne a korutina pracuje dál pro zaniklou obrazovku. | Nejdřív `catch (e: CancellationException) { throw e }`, pak jen konkrétní `IOException`, `HttpException`, `SerializationException` |

## Odpovědi na otázky

**Chyba mimo Kotlin a Json:** je to chybějící oprávnění INTERNET v manifestu (chyba 4). Hláška je stejná jako u uživatele
bez připojení, protože systém aplikaci bez oprávnění zablokuje už při překladu jména (DNS) a OkHttp dostane tutéž
`UnknownHostException`. Proto je dobré nejdřív ověřit síť curlem nebo Chromem v emulátoru: když funguje tam a ne v aplikaci,
chyba je v aplikaci.

**Proč hláška 7 nemá stack trace a přesto je nejzávažnější:** nic nespadne, protože `catch (e: Exception)` výjimku zrušení
tiše spolkne. Právě proto je nebezpečná: chyba se neprojeví při testování, ale za běhu plýtvá sítí a baterií a zapisuje stav
pro obrazovku, kterou už nikdo nemá otevřenou. Ostatních šest chyb se ozve hned a nahlas.

## Ověření opravené verze (emulátor API 36)

- Online: obrazovka ukáže „Zlín: −0.2 °C“.
- Letadlový režim a nový start: „Předpověď se nepodařilo stáhnout.“ s tlačítkem „Zkusit znovu“, ne prázdná plocha.
- Po vypnutí letadlového režimu a „Zkusit znovu“ se teplota načte.
- Kolečko a data nejsou nikdy vidět zároveň: stav je `sealed interface` a `when` kreslí vždy jen jednu větev.
- V Logcatu procesu aplikace není žádná výjimka.
