package cz.utb.meteodenik.rozbite

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.URL
import java.util.concurrent.TimeUnit

data class RozbityStav(
    val nacitaSe: Boolean = false,
    val vysledek: String = "",
    val chyba: String? = null
)

class RozbityViewModel : ViewModel() {

    private val _stav = MutableStateFlow(RozbityStav())
    val stav: StateFlow<RozbityStav> = _stav.asStateFlow()

    // OPRAVA A: blokující síťové volání běží na Dispatchers.IO, chyba sítě se ukáže ve stavu
    fun nactiPredpoved() {
        viewModelScope.launch {
            _stav.update { it.copy(nacitaSe = true, chyba = null) }
            try {
                val text = withContext(Dispatchers.IO) {
                    URL("https://api.open-meteo.com/v1/forecast?latitude=49.2&longitude=17.7&current=temperature_2m").readText()
                }
                _stav.update { it.copy(nacitaSe = false, vysledek = text.take(80)) }
            } catch (e: IOException) {
                _stav.update { it.copy(nacitaSe = false, chyba = e.message) }
            }
        }
    }

    // OPRAVA B: práce patří obrazovce, takže viewModelScope; po odchodu z obrazovky se zruší
    fun ulozNaPozadi() {
        viewModelScope.launch {
            delay(10_000)
            Log.i("Rozbite", "Hotovo, zapisuji do stavu obrazovky")
            _stav.update { it.copy(vysledek = "uloženo") }
        }
    }

    // OPRAVA C: smyčka kooperuje se zrušením, zrušení se nespolkne a stav se zapisuje až na Main
    fun dlouhyVypocet() {
        viewModelScope.launch {
            try {
                val soucet = withContext(Dispatchers.Default) {
                    var soucet = 0.0
                    repeat(50_000_000) {
                        if (it % 1_000_000 == 0) ensureActive()
                        soucet += kotlin.math.sqrt(it.toDouble())
                    }
                    soucet
                }
                _stav.update { it.copy(vysledek = "součet ${soucet.toInt()}") }
            } catch (e: CancellationException) {
                Log.i("Rozbite", "Výpočet zrušen")
                throw e
            }
        }
    }

    // OPRAVA D: interval aspoň 15 minut a unikátní úloha, aby každé klepnutí nepřidalo další kopii
    fun naplanuj(context: Context) {
        val pozadavek = PeriodicWorkRequestBuilder<PrazdnyWorker>(
            repeatInterval = 15, repeatIntervalTimeUnit = TimeUnit.MINUTES
        ).build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "prazdny-worker",
            ExistingPeriodicWorkPolicy.KEEP,
            pozadavek
        )
    }
}

class PrazdnyWorker(c: Context, p: WorkerParameters) : CoroutineWorker(c, p) {
    override suspend fun doWork(): Result {
        Log.i("Rozbite", "PrazdnyWorker probehl")
        return Result.success()
    }
}
