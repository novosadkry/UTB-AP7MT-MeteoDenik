package cz.utb.meteodenik.data.nastaveni

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

private val Context.nastaveniDataStore: DataStore<Preferences> by
    preferencesDataStore(name = "nastaveni")

enum class JednotkaTeploty { CELSIUS, FAHRENHEIT }

interface Nastaveni {
    val jednotka: Flow<JednotkaTeploty>
    val posledniMestoId: Flow<Int?>
    suspend fun nastavJednotku(jednotka: JednotkaTeploty)
    suspend fun zapamatujMesto(id: Int)
}

@Singleton
class NastaveniUloziste @Inject constructor(
    @ApplicationContext private val context: Context
) : Nastaveni {

    private object Klice {
        val JEDNOTKA = stringPreferencesKey("jednotka_teploty")
        val POSLEDNI_MESTO = intPreferencesKey("posledni_mesto_id")
    }

    // Poškozený soubor nesmí shodit aplikaci, proto se IOException mění na prázdné nastavení.
    private val prefs: Flow<Preferences> = context.nastaveniDataStore.data
        .catch { chyba -> if (chyba is IOException) emit(emptyPreferences()) else throw chyba }

    override val jednotka: Flow<JednotkaTeploty> = prefs
        .map { p ->
            val ulozena = p[Klice.JEDNOTKA]
            JednotkaTeploty.entries.firstOrNull { it.name == ulozena } ?: JednotkaTeploty.CELSIUS
        }
        .distinctUntilChanged()

    override val posledniMestoId: Flow<Int?> = prefs
        .map { it[Klice.POSLEDNI_MESTO] }
        .distinctUntilChanged()

    override suspend fun nastavJednotku(jednotka: JednotkaTeploty) {
        context.nastaveniDataStore.edit { it[Klice.JEDNOTKA] = jednotka.name }
    }

    override suspend fun zapamatujMesto(id: Int) {
        context.nastaveniDataStore.edit { it[Klice.POSLEDNI_MESTO] = id }
    }
}
