package cz.utb.meteodenik.data

import android.content.Context
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

data class MestoZProvideru(val id: Long, val nazev: String, val teplota: Double?)

@Singleton
class MestaProviderKlient @Inject constructor(
    @ApplicationContext private val context: Context
) {
    suspend fun precti(uri: Uri): List<MestoZProvideru> = withContext(Dispatchers.IO) {
        val vysledek = mutableListOf<MestoZProvideru>()
        context.contentResolver.query(
            uri,
            arrayOf(MestaKontrakt.SLOUPEC_ID, MestaKontrakt.SLOUPEC_NAZEV, MestaKontrakt.SLOUPEC_TEPLOTA),
            null, null,
            "${MestaKontrakt.SLOUPEC_NAZEV} ASC"
        )?.use { c ->
            while (c.moveToNext()) {
                vysledek += MestoZProvideru(
                    id = c.getLong(0),
                    nazev = c.getString(1),
                    teplota = if (c.isNull(2)) null else c.getDouble(2)
                )
            }
        }
        vysledek
    }

    fun typ(uri: Uri): String? = context.contentResolver.getType(uri)
}
