# Lekce 10 – vlastní ContentProvider (cvičení 10.2)

Emulátor API 36, 15. 12. 2026. `MestaProvider` (authority `cz.utb.meteodenik.provider`, `exported="false"`) rozlišuje
přes `UriMatcher` adresy `…/mesta` a `…/mesta/#`, respektuje projekci (`MatrixCursor`), vrací MIME typy dir/item,
`insert()` jen na seznam, `delete()` jen na jedno město, `update()` vyhazuje `UnsupportedOperationException`.
Data bere z Roomu přes `@EntryPoint`; klient (`MestaProviderKlient`) čte přes `ContentResolver` na `Dispatchers.IO`
s `use { }` a `ProviderTestViewModel` Context nedostává.

Obrazovka Provider (tlačítko na seznamu měst):

| Tlačítko | Výsledek |
|---|---|
| Všechna města | `2: Brno (4,8 °C)`, `3: Ostrava (4,0 °C)`, `1: Zlín (3,6 °C)` |
| Město č. 2 | `2: Brno (4,8 °C)` |
| Neznámá cesta | `Neznámé URI: content://cz.utb.meteodenik.provider/pocasi (kód -1)` |

Logcat (`getType()` z aplikace):

```
Typ seznamu: vnd.android.cursor.dir/vnd.cz.utb.meteodenik.mesto
Typ města 3: vnd.android.cursor.item/vnd.cz.utb.meteodenik.mesto
```

Cizí přístup (`adb shell content query --uri content://cz.utb.meteodenik.provider/mesta --projection _id:nazev`,
stejně tak `content gettype`):

```
java.lang.SecurityException: Permission Denial: opening provider cz.utb.meteodenik.data.MestaProvider from (null) (pid=4177, uid=2000) that is not exported from UID 10217
```

![Obrazovka Provider](lekce-10-provider.png)
