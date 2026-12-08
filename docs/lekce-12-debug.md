# Lekce 12 – debug: čtyři poruchy, čtyři hlášky

| Porucha | Příčina | Oprava (jeden řádek) |
|---|---|---|
| (i) Build projde, start spadne na `MeteoDatabaze_Impl does not exist. Is Room annotation processor correctly configured?` | `room-compiler` je v konfiguraci `annotationProcessor`, kterou KSP nečte, takže Room svůj kód nevygeneroval | `ksp(libs.androidx.room.compiler)` místo `annotationProcessor(…)` |
| (ii) Žádná hláška, po vložení se seznam nezmění, nový záznam je vidět až po restartu | DAO vrací jednorázový `suspend fun … : List` a `flow { emit(…) }` z něj vydá jedinou hodnotu, takže Room nemá jak ohlásit změnu tabulky | `fun sledujMesta(): Flow<List<MestoEntity>>` v DAO (bez `suspend`) a v Repository `dao.sledujMesta().map { … }` |
| (iii) První otevření seznamu spadne na `A migration from 1 to 2 was required but not found` | `version` zvýšená na 2 bez migrace a builder nemá ani `fallbackToDestructiveMigration` | `.addMigrations(MIGRACE_1_2)` s `ALTER TABLE mesta ADD COLUMN poznamka TEXT NOT NULL DEFAULT ''` (ve vývoji případně `.fallbackToDestructiveMigration(dropAllTables = true)`) |
| (iv) Okamžitý pád: `Hilt Activity must be attached to an @HiltAndroidApp Application. Found: class cz.utb.meteodenik.MeteoAplikace` | `MeteoAplikace` v manifestu je a Android ji vytvořil (proto „Found“), ale chybí jí anotace, takže Hilt nemá kořen grafu | `@HiltAndroidApp` nad `class MeteoAplikace : Application()` |

U (iv) by věta bez zápisu v manifestu skončila otázkou „Did you forget to specify your Application's class name in your
manifest's `<application />`'s android:name attribute?“, protože by běžela výchozí `Application`.
