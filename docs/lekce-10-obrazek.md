# Lekce 10 – obrázek města přes systémový výběr souborů (krok 3 průchodu)

Emulátor API 36, 15. 12. 2026. Na detailu města je tlačítko „Vybrat obrázek města“ (`OpenDocument`, `image/*`).
Adresa obrázku se ukládá jako text do vlastního DataStore `obrazky_mest` (`ObrazkyMest`), načítání bitmapy běží na
`Dispatchers.IO` (`ObrazekCteni`).

| Pokus | Výsledek po `adb reboot` |
|---|---|
| s `takePersistableUriPermission(uri, FLAG_GRANT_READ_URI_PERMISSION)` | obrázek je na detailu vidět, v Logcatu žádná `Permission Denial` |
| dočasně bez tohoto řádku | obrázek zmizel, Logcat: `SecurityException: Permission Denial: opening provider com.android.providers.media.MediaDocumentsProvider from ProcessRecord{… cz.utb.meteodenik/u0a217} … requires that you obtain access using ACTION_OPEN_DOCUMENT or related APIs` |

![Detail Zlína s vybraným obrázkem](lekce-10-obrazek-mesta.png)
