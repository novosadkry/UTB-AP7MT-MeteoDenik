# Lekce 12 – Repository na offline-first (cvičení 12.2)

Emulátor API 36, 8. 12. 2026. Čtení jde jen z Roomu (`MeteoRepository.sledujMesta(): Flow`), obnova
(`obnovPocasi(): DuvodSelhani?`) data nevrací, jen je zapíše do databáze. Cache v paměti z lekce 11 je pryč
a `MestaViewModel` skládá stav přes `combine(databáze, DataStore, stav akce).stateIn(WhileSubscribed(5_000))`.

| Krok | Co jsem udělal | Výsledek |
|---|---|---|
| 1 | aplikace online | Brno 1,7 °C, Ostrava 1,8 °C, Zlín −0,5 °C |
| 2 | letadlový režim, ukončení aplikace a nové spuštění | stejný seznam s posledními hodnotami a nad ním „Nejste připojeni k internetu…“ se Zkusit znovu, žádná prázdná obrazovka |
| 3 | síť zapnout, Obnovit | hláška zmizela; v tabulce `zaznamy` přibyla nová měření (celkem 15 řádků) |
| 4 | znovu letadlový režim a nové spuštění | poslední hodnoty zůstaly a hláška se ukázala znovu |

Hodnoty se mezi kroky 1 a 3 neliší, protože Open-Meteo aktualizuje měření po 15 minutách (čas měření 19:30).
Že obnova proběhla, dokazují nové řádky v databázi.

![Offline po restartu: poslední data a hláška](lekce-12-offline.png)
