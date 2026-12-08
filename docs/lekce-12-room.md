# Lekce 12 – Room s Flow a Hilt (cvičení 12.1)

Emulátor API 36, 8. 12. 2026. Obsah databáze je vytažený z `databases/meteo.db` aplikace (`adb shell run-as`),
snímek z Database Inspectoru v Android Studiu doplnit ručně.

- Po vymazání dat aplikace je databáze prázdná a seznam ukáže „Zatím tu není žádné město. Přidejte první.“
  V kódu žádná zadrátovaná města nejsou.
- Přidal jsem Brno, Zlin a Ostravu přes pole Název města. Souřadnice dohledá geokódovací API Open-Meteo
  („Zlin“ najde jako „Zlín“). Každé město se objevilo v seznamu samo, bez tlačítka Obnovit, protože obrazovka
  sbírá `Flow` z `MestoDao.sledujMestaSMerenimi()`.
- Neexistující název („Xyzqwk“) se nepřidá a pole ukáže „Město se nepodařilo najít.“
- Po restartu aplikace jsou všechna tři města i měření pořád v databázi.

Tabulka `mesta`:

| id | nazev | zem_sirka | zem_delka |
|---|---|---|---|
| 1 | Brno | 49.19522 | 16.60796 |
| 2 | Zlín | 49.22645 | 17.67065 |
| 3 | Ostrava | 49.83465 | 18.28204 |

Tabulka `zaznamy` (výběr): `(mesto_id 1, 1.7 °C, DEST)`, `(2, −0.5 °C, POLOJASNO)`, `(3, 1.8 °C, POLOJASNO)`;
každá obnova přidá nové měření.

Schéma databáze je v `app/schemas/cz.utb.meteodenik.data.local.MeteoDatabaze/1.json`.

![Seznam po přidání tří měst](lekce-12-pridani.png)
