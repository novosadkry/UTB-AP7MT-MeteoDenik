package cz.utb.meteodenik.data

import android.content.ContentProvider
import android.content.ContentUris
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import cz.utb.meteodenik.data.local.MestoDao
import cz.utb.meteodenik.data.local.MestoEntity
import cz.utb.meteodenik.data.local.MestoProProvider
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

class MestaProvider : ContentProvider() {

    private companion object {
        const val KOD_SEZNAM = 1
        const val KOD_JEDEN = 2
    }

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface MestaProviderVstup {
        fun mestoDao(): MestoDao
    }

    // Hilt do provideru vkládat neumí a onCreate() běží ještě před Application.onCreate(),
    // proto si provider DAO vezme sám a líně, až při prvním dotazu.
    private val dao: MestoDao by lazy {
        val aplikace = requireNotNull(context).applicationContext
        EntryPointAccessors.fromApplication(aplikace, MestaProviderVstup::class.java).mestoDao()
    }

    private val matcher = UriMatcher(UriMatcher.NO_MATCH).apply {
        addURI(MestaKontrakt.AUTHORITY, MestaKontrakt.CESTA_MESTA, KOD_SEZNAM)
        addURI(MestaKontrakt.AUTHORITY, "${MestaKontrakt.CESTA_MESTA}/#", KOD_JEDEN)
    }

    override fun onCreate(): Boolean = true

    override fun getType(uri: Uri): String? = when (matcher.match(uri)) {
        KOD_SEZNAM -> MestaKontrakt.TYP_SEZNAM
        KOD_JEDEN -> MestaKontrakt.TYP_JEDEN
        else -> null
    }

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor {
        val sloupce = projection ?: arrayOf(
            MestaKontrakt.SLOUPEC_ID, MestaKontrakt.SLOUPEC_NAZEV, MestaKontrakt.SLOUPEC_TEPLOTA
        )
        val data: List<MestoProProvider> = when (val kod = matcher.match(uri)) {
            KOD_SEZNAM -> dao.mestaProProvider()
            KOD_JEDEN -> {
                val id = ContentUris.parseId(uri)
                dao.mestaProProvider().filter { it.id.toLong() == id }
            }
            else -> throw IllegalArgumentException("Neznámé URI: $uri (kód $kod)")
        }

        val cursor = MatrixCursor(sloupce, data.size)
        data.forEach { m ->
            val radek = cursor.newRow()
            sloupce.forEach { jmeno ->
                radek.add(
                    when (jmeno) {
                        MestaKontrakt.SLOUPEC_ID -> m.id.toLong()
                        MestaKontrakt.SLOUPEC_NAZEV -> m.nazev
                        MestaKontrakt.SLOUPEC_SIRKA -> m.sirka
                        MestaKontrakt.SLOUPEC_DELKA -> m.delka
                        MestaKontrakt.SLOUPEC_TEPLOTA -> m.teplota
                        else -> throw IllegalArgumentException("Neznámý sloupec: $jmeno")
                    }
                )
            }
        }
        context?.contentResolver?.let { cursor.setNotificationUri(it, uri) }
        return cursor
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri? {
        require(matcher.match(uri) == KOD_SEZNAM) { "Vkládat lze jen do $uri" }
        val hodnoty = values ?: throw IllegalArgumentException("Chybí hodnoty")
        val nazev = hodnoty.getAsString(MestaKontrakt.SLOUPEC_NAZEV)
            ?: throw IllegalArgumentException("Chybí sloupec ${MestaKontrakt.SLOUPEC_NAZEV}")
        val sirka = hodnoty.getAsDouble(MestaKontrakt.SLOUPEC_SIRKA)
            ?: throw IllegalArgumentException("Chybí sloupec ${MestaKontrakt.SLOUPEC_SIRKA}")
        val delka = hodnoty.getAsDouble(MestaKontrakt.SLOUPEC_DELKA)
            ?: throw IllegalArgumentException("Chybí sloupec ${MestaKontrakt.SLOUPEC_DELKA}")

        val noveId = dao.vlozMestoBlokujici(MestoEntity(nazev = nazev, sirka = sirka, delka = delka))
        if (noveId == -1L) return null
        context?.contentResolver?.notifyChange(uri, null)
        return ContentUris.withAppendedId(MestaKontrakt.URI_MESTA, noveId)
    }

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int {
        require(matcher.match(uri) == KOD_JEDEN) { "Mazat lze jen jedno město: mesta/<id>" }
        val smazano = dao.smazMestoBlokujici(ContentUris.parseId(uri).toInt())
        if (smazano > 0) context?.contentResolver?.notifyChange(MestaKontrakt.URI_MESTA, null)
        return smazano
    }

    // Úpravu města zatím nikdo nepotřebuje a souřadnice se mění jen novým geokódováním, proto ji provider nenabízí.
    override fun update(
        uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?
    ): Int = throw UnsupportedOperationException("MestaProvider je jen pro čtení, vkládání a mazání")
}
