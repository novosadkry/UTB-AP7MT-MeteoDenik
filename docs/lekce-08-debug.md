# Lekce 08 – debug: čtyři chyby v jedné obrazovce

Emulátor Medium_Phone_API_36.0 (API 36). Opravený kód je v commitu `Cviceni 8.6`, soubor
`app/src/main/java/cz/utb/meteodenik/rozbite/RozbityStav.kt`. Podle zadání je balíček v dalším commitu smazaný.

| # | Příznak | Příčina v kódu | Mechanismus | Oprava |
|---|---|---|---|---|
| 1 | Po dvou otevřeních detailu ukazuje počítadlo 2, po otočení 0. Seznam měst zůstane. | `var pocetOtevreni by remember { mutableStateOf(0) }` v `RozbitySeznam` | `remember` drží hodnotu jen v kompozici. Otočení zničí aktivitu i s kompozicí, takže počítadlo začne znovu od 0. Seznam přežije, protože je ve ViewModelu. | `rememberSaveable { mutableIntStateOf(0) }`: hodnota jde do uloženého stavu a otočení přežije. |
| 2 | „Vymazat“ smaže seznam, ačkoli ViewModel žádnou metodu na mazání nemá. | `val uiState = MutableStateFlow(...)` je veřejný a tlačítko volá `viewModel.uiState.value = RozbityUiState()` | Veřejný `MutableStateFlow` dovolí UI zapsat do stavu přímo. Tím se porušuje jednosměrný tok dat a za konzistenci stavu už ViewModel neručí. | Soukromý `_uiState`, veřejně jen `StateFlow` přes `asStateFlow()` a metoda `vymaz()`, kterou UI zavolá. |
| 3 | Po čtyřech otočeních a vynuceném GC (`am dumpheap`) hlásí `dumpsys meminfo` `Activities: 2`, po opravě `Activities: 1`. | `RozbityViewModel(private val context: Context)` vytvořený přes `RozbitaFactory(LocalContext.current)` | `LocalContext` je aktivita. ViewModel přežívá otočení, a proto drží odkaz na první, už zničenou aktivitu a GC ji nemůže uvolnit. | `Context` z ViewModelu pryč. `nazevAplikace()` ho jako jediná potřebovala a nikdo ji nevolal, proto zmizela taky. Bez parametru konstruktoru umí ViewModel vytvořit výchozí fabrika, takže `RozbitaFactory` není potřeba a celá je smazaná. |
| 4 | Klepnutí na město shodí aplikaci: `IllegalArgumentException: Navigation destination that matches route detail/1 cannot be found in the navigation graph` | `composable("detail")` proti `navigate("detail/${mesto.id}")` | Řetězcová cesta `detail/1` neodpovídá žádné registrované cestě (`detail` nemá argument), a protože jsou to jen řetězce, překladač neshodu nepozná a chyba přijde až za běhu. | Typové destinace `@Serializable RozbitySeznamCil` a `RozbityDetailCil(mestoId: Int)`, přechod `navigate(RozbityDetailCil(id))`. Obrazovka navíc nedostává `navController`, jen lambdu `onMestoKliknuto`. |

Po opravě navíc `collectAsState()` nahradilo `collectAsStateWithLifecycle()`.

## Ověření po opravě

- Dvakrát detail a čtyři otočení: počítadlo ukazuje 2.
- „Vymazat“ volá `viewModel.vymaz()`, UI do stavu nezapisuje.
- `dumpsys meminfo` po třech vynucených GC: `Activities: 1`. Rozbitá verze ve stejném postupu: `Activities: 2`.
- Klepnutí na Zlín otevře „Detail 1“, crash buffer je prázdný.
