# Lekce 10 – debug: čtyři chyby (cvičení 10.6)

Kód ze zadání pracuje s tabulkou `zaznamy` s poznámkami, kterou MeteoDeník nemá, proto ho do projektu nevkládám.
Opravené podoby týchž vzorů jsou v projektu: sdílení souboru v `data/CsvExport.kt` a `ui/mesta/TlacitkoExportCsv.kt`
(cvičení 10.1), provider v `data/MestaProvider.kt` a čtení přes resolver v `data/MestaProviderKlient.kt` (cvičení 10.2).

## 1. Soubor poslaný jako `file://` (pád)

**Hláška:** `FATAL EXCEPTION: main` a `android.os.FileUriExposedException: file:///data/user/0/cz.utb.meteodenik/files/zaznamy.txt exposed beyond app through ClipData.Item.getUri()`.

**Proč:** `Uri.fromFile(soubor)` je jen cesta do sandboxu, ke které příjemce nemá přístup a která nenese žádné oprávnění.
Od API 24 systém takovou adresu v intentu odmítne už u odesílatele. Navíc chybí FileProvider v manifestu a zápis
souboru běží na hlavním vlákně.

**Oprava:** FileProvider v manifestu (`exported="false"`, `grantUriPermissions="true"`, `file_paths.xml`), adresa přes
`FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", soubor)`, `addFlags(FLAG_GRANT_READ_URI_PERMISSION)`,
`Intent.createChooser(…)` a zápis souboru ve `withContext(Dispatchers.IO)`.

## 2. Neuzavřený kurzor (pád až po stovkách dotazů)

**Hláška:** nejdřív se StrictMode `LeakedClosableViolation: A resource was acquired at attached stack trace but never released`,
po několika stech hledáních `CursorWindowAllocationException: Could not allocate CursorWindow … of size 2097152 due to error -12`.

**Proč:** `VyhledavaniZaznamu` kurzor jen spočítá a nikdy nezavře. Každý kurzor drží okno sdílené paměti (2 MB),
takže při každém novém znaku v hledání jedno okno uteče, až dojde paměť. Dotaz navíc běží na hlavním vlákně.

**Oprava:** `context.contentResolver.query(…)?.use { it.count } ?: 0` uvnitř `withContext(Dispatchers.IO)`, ideálně
v datové vrstvě (třída s `@ApplicationContext`) a ne v composable funkci.

## 3. Exportovaný provider bez oprávnění (žádná hláška, nejnebezpečnější)

**Hláška:** žádná. Problém ukáže až cizí dotaz: `adb shell content query --uri content://cz.utb.meteodenik.zaznamy/zaznamy`
vypíše všechny řádky včetně poznámek a souřadnic (`poznamka=schuzka s vedoucim prace ve 14:00, lat=49.2, lon=17.66`).

**Proč:** `android:exported="true"` bez `readPermission` znamená, že data smí číst kterákoli aplikace v telefonu bez
jakéhokoli dialogu. Útočník (třeba aplikace na svítilnu s milionem instalací) tak získá soukromé poznámky uživatele,
z nich jeho schůzky a ze souřadnic místa, kde pobývá – a to tiše, bez oprávnění k poloze. Provider navíc vrací
`text/plain` jako MIME typ tabulky a vždy všechny sloupce (projekce se ignoruje).

**Oprava:** `android:exported="false"` (MeteoDeník svá data nikomu cizímu nabízet nepotřebuje). Kdyby klient existoval,
pak vlastní oprávnění s `protectionLevel="signature"`, žádné citlivé sloupce v projekci a správné MIME typy
`vnd.android.cursor.dir/…` a `vnd.android.cursor.item/…`. Ověření: `adb shell content query` skončí
`SecurityException: Permission Denial … that is not exported`.

## 4. SQL injection přes `selection` (žádná hláška)

**Hláška:** žádná. Hledání `' OR '1'='1` vrátí všechny záznamy místo žádného a přes `' UNION SELECT …` lze číst
i jiné tabulky databáze.

**Proč:** text od uživatele se skládá přímo do SQL (`"poznamka LIKE '%$hledany%'"`) a provider pak ještě sám spojuje
`_id = $id` z `lastPathSegment` a cizí `selection` do jednoho řetězce. Uvozovka v textu ukončí řetězec a zbytek se
vykoná jako příkaz.

**Oprava:** zástupné znaky: `selection = "poznamka LIKE ?"`, `selectionArgs = arrayOf("%$hledany%")`; v provideru
`ContentUris.parseId(uri)` a `"_id = ?"` s argumentem místo skládání textu (nebo, jako v `MestaProvider`, `selection`
vůbec nepřijímat a filtrovat přes Room s parametry).
