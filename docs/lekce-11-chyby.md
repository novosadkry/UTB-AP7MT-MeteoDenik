# Lekce 11 – tři stavy UI a různé chyby (cvičení 11.2)

Emulátor Medium_Phone_API_36.0 (API 36), 24. 11. 2026. Řádky z Logcatu jsou z `HttpLoggingInterceptor` (tag `OkHttp`).
Všechny dočasné změny v kódu jsem po pořízení snímku vrátil a odevzdaná verze načítá data normálně.

## Tři stavy

| Stav | Co je na obrazovce | Snímek |
|---|---|---|
| Načítání | lineární indikátor nad seznamem (zachyceno s dočasným `delay(3000)` v `obnov()`) | ![](lekce-11-nacitani.png) |
| Úspěch | teploty se slovním popisem, žádná hláška | ![](lekce-11-seznam.png) |
| Chyba | text ze `strings.xml` a tlačítko Zkusit znovu; po zapnutí sítě a klepnutí se data načetla (v Logcatu 3× `--> GET`, hláška zmizela) | viz níže |

## Vyvolané chyby

| # | Jak vyvoláno | Řádek z Logcatu | DuvodSelhani | Hláška | Snímek |
|---|---|---|---|---|---|
| 1 | letadlový režim, aplikace spuštěná znovu | `<-- HTTP FAILED: java.net.UnknownHostException: Unable to resolve host "api.open-meteo.com"` | `BEZ_PRIPOJENI` | Nejste připojeni k internetu. Zkontrolujte Wi-Fi nebo mobilní data. | ![](lekce-11-chyba-bez-pripojeni.png) |
| 2 | dočasně `readTimeout(1, TimeUnit.MILLISECONDS)` v `Sit.kt` | `<-- HTTP FAILED: java.net.SocketTimeoutException: Read timed out.` | `SERVER_NEODPOVIDA` | Server neodpovídá. Zkuste to prosím za chvíli. | ![](lekce-11-chyba-timeout.png) |
| 3 | dočasně `@GET("v1/neexistuje")` v `MeteoApi.kt` | `<-- 404 Not Found https://api.open-meteo.com/v1/neexistuje?...` | `CHYBA_POZADAVKU` | Data se nepovedlo načíst. Zkuste město odebrat a přidat znovu. | ![](lekce-11-chyba-404.png) |

Hlášky u letadlového režimu (1) a u špatné adresy (3) se liší, protože jde o jiné výjimky: v (1) se nepodaří přeložit jméno serveru,
v (3) server odpoví a vrátí kód 404 (`HttpException`).

## Poznámka: letadlový režim při běžící aplikaci

Když jsem letadlový režim zapnul až po načtení dat a klepl na Obnovit, přišla místo `UnknownHostException` tato výjimka:
`<-- HTTP FAILED: java.net.ConnectException: Failed to connect to api.open-meteo.com/157.90.83.168:443`.
Adresa serveru byla z předchozího dotazu v DNS cache, takže selhalo až navázání spojení. `ConnectException` je potomek `IOException`,
proto skončila v poslední větvi `JINA_CHYBA_SITE` s hláškou „Spojení se nepovedlo dokončit.“ Už načtené teploty přitom zůstaly
na obrazovce (pravidlo „data se při chybě neschovávají“). ![](lekce-11-chyba-jina-site.png)
