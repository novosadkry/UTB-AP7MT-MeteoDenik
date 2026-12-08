package cz.utb.meteodenik.data

import android.util.Log
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Named
import kotlin.random.Random

class HistorieZdroj @Inject constructor(
    @Named("io") private val ioDispatcher: CoroutineDispatcher
) {
    suspend fun tydenniHistorie(nazevMesta: String): List<Double> = withContext(ioDispatcher) {
        Log.d("Vlakna", "tydenniHistorie začátek: ${Thread.currentThread().name}")
        Thread.sleep(2000) // simulace blokující knihovny třetí strany, kterou nejde přepsat
        if (Random.nextInt(4) == 0) error("Historie není k dispozici")
        List(7) { Random.nextDouble(-5.0, 28.0) }.also {
            Log.d("Vlakna", "tydenniHistorie konec: ${Thread.currentThread().name}")
        }
    }
}
