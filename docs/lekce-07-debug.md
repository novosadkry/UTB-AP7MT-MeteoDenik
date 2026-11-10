# Lekce 07 – debug: čtyři chyby v jedné obrazovce

Opravený kód je v `app/src/main/java/cz/utb/meteodenik/ui/RozbityMestaSeznam.kt`.

| Chyba | Vinný řádek | Proč | Oprava |
|---|---|---|---|
| A – do pole nejde psát | `var novyNazev = ""` | Obyčejná lokální proměnná: zápis v `onValueChange` nevyvolá rekompozici, a i kdyby k ní došlo, proměnná se znovu nastaví na `""`. Pole ukazuje jen `value`, takže zůstává prázdné. Tlačítko Přidat čte tutéž proměnnou, ta je vždy prázdná, a proto nic nepřidá. | `var novyNazev by rememberSaveable { mutableStateOf("") }` |
| B – text se dotýká hrany odznaku | `.padding(8.dp).background(...)` | Modifikátory se aplikují zleva doprava: padding nejdřív zmenší plochu a pozadí se kreslí až uvnitř ní, těsně kolem písmen. Osm dp mezery tak zůstane nevybarvených vně. | `.background(...).padding(8.dp)`: pozadí přes celou plochu, padding až uvnitř něj |
| C – po smazání se rozbalí jiné město | `items(mesta) { ... }` bez `key` | Stav `remember` v položce je bez klíče svázaný s pozicí v seznamu. Po smazání Zlína se všechno posune o jednu nahoru a rozbalený stav třetí pozice (Ostrava) zdědí Olomouc. | `items(mesta, key = { it }) { ... }`. Název je klíč jen proto, že položky jsou `String`, takže přidání musí odmítnout duplikát (`novyNazev !in mesta`), jinak by aplikace spadla na `Key "Brno" was already used`. Proto má `Mesto` v `MestaScreen.kt` vlastní `id`. |
| D – texty natvrdo v kódu | `Text("Název města")`, `"Přidat"`, `"Počet měst: ..."`, `"Smazat"`, `"Teplotu doplníme..."` | Lint hlídá natvrdo zapsané texty jen v XML rozvrženích, v Compose ne. Texty nejde přeložit a porušují pravidlo z lekce 06. | `stringResource(...)` s řetězci v `values/strings.xml` a `values-en/strings.xml` (`mesto_pole_label`, `mesto_pridat`, `mesto_smazat`, `debug_pocet_mest`, `debug_teplota_pozdeji`) |

## Architektonická vada navíc

I po opravách je to jedna funkce, která drží stav a zároveň kreslí UI. Do `@Preview` se čtyřmi
konkrétními městy ji dostat nejde, protože si seznam vytváří sama v `remember`. Správně by byla
rozdělená jako `MestaObrazovka` (stav) a `MestaObsah` (bezstavové UI, data a lambdy v parametrech).
