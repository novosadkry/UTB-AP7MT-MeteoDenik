package cz.utb.meteodenik.data.nastaveni

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

private val Context.obrazkyDataStore: DataStore<Preferences> by
    preferencesDataStore(name = "obrazky_mest")

@Singleton
class ObrazkyMest @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private fun klic(mestoId: Int) = stringPreferencesKey("obrazek_$mestoId")

    fun adresa(mestoId: Int): Flow<String?> = context.obrazkyDataStore.data
        .catch { chyba -> if (chyba is IOException) emit(emptyPreferences()) else throw chyba }
        .map { it[klic(mestoId)] }

    suspend fun uloz(mestoId: Int, adresa: String) {
        context.obrazkyDataStore.edit { it[klic(mestoId)] = adresa }
    }
}
