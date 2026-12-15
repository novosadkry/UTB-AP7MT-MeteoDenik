# Lekce 10 – export deníku do CSV a jeho sdílení (cvičení 10.1)

Emulátor API 36 (obraz Google Play), 15. 12. 2026.

- V horní liště seznamu je ikona sdílení (`TlacitkoExportCsv`, popis pro čtečku `export_csv_popis`).
- Klepnutí zapíše `files/export/meteodenik.csv` na `Dispatchers.IO` a otevře systémový share sheet
  (`Intent.createChooser`) s intentem `ACTION_SEND`, typem `text/csv`, `EXTRA_STREAM` s adresou
  `content://cz.utb.meteodenik.fileprovider/export/meteodenik.csv` a `FLAG_GRANT_READ_URI_PERMISSION`.
- Žádná `FileUriExposedException`: adresu vyrábí `FileProvider.getUriForFile`, ne `Uri.fromFile`.

Obsah souboru (vytažený z privátního úložiště přes `adb exec-out run-as cz.utb.meteodenik cat …`), 63 B, UTF-8 s BOM:

```
id;mesto;teplota
2;"Brno";4,8
3;"Ostrava";3,9
1;"Zlín";3,5
```

FileProvider je `exported="false"`: přístup bez grantu (`adb shell content read --uri content://cz.utb.meteodenik.fileprovider/export/meteodenik.csv`)
skončí `SecurityException: Permission Denial: opening provider androidx.core.content.FileProvider … that is not exported`.

Na tomto obrazu emulátoru share sheet nabízí jen Quick Share, Drive a Gmail, které potřebují účet; aplikace Files od Googlu
tu není. Uložení do `/sdcard/Download/meteodenik.csv` přes Files je potřeba doložit na emulátoru, kde Files je.

![Share sheet se souborem meteodenik.csv](lekce-10-share-sheet.png)
