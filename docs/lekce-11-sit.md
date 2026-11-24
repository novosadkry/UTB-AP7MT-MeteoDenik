# Lekce 11 – doklad o síťových požadavcích (cvičení 11.1)

Emulátor Medium_Phone_API_36.0 (API 36), 24. 11. 2026. Hodnoty z `HttpLoggingInterceptor` (Logcat, tag `OkHttp`);
snímky z Network Inspectoru v Android Studiu doplnit ručně.

| Město | URL | Kód | Doba | Velikost těla |
|---|---|---|---|---|
| Zlín | `https://api.open-meteo.com/v1/forecast?latitude=49.2265&longitude=17.6683&current=temperature_2m%2Crelative_humidity_2m%2Cweather_code%2Cwind_speed_10m&timezone=auto` | 200 OK | 861 ms | 482 B |
| Brno | `…?latitude=49.1951&longitude=16.6068&…` | 200 OK | 150 ms | 481 B |
| Ostrava | `…?latitude=49.8209&longitude=18.2625&…` | 200 OK | 24 ms | 480 B |

`Content-Type: application/json; charset=utf-8`. URL je totožná s příkazem `curl` až na čárky zakódované jako `%2C`.

Teploty v aplikaci (Zlín −0,2 °C, Brno 0,7 °C, Ostrava 1,2 °C) se shodovaly s `curl` spuštěným ve stejnou chvíli.
Po otevření detailu Zlína zůstaly v Logcatu jen tři požadavky: detail si počasí vzal z cache `MeteoRepositoryImpl`.

![Seznam měst](lekce-11-seznam.png) ![Detail Zlína](lekce-11-detail.png)
