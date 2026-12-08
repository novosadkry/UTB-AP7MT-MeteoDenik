package cz.utb.meteodenik.prace

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.data.MeteoRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class AktualizaceWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted parametry: WorkerParameters,
    private val repository: MeteoRepository
) : CoroutineWorker(appContext, parametry) {

    override suspend fun doWork(): Result {
        val vynutit = inputData.getBoolean(KLIC_VYNUTIT, false)
        val duvod = repository.obnovPocasi(vynutit)
        return when {
            duvod == null -> {
                Log.i(TAG, "Počasí obnoveno (pokus ${runAttemptCount + 1})")
                Result.success(workDataOf(KLIC_OBNOVENO_V to System.currentTimeMillis()))
            }
            duvod in NEMA_SMYSL_OPAKOVAT -> Result.failure(workDataOf(KLIC_DUVOD to duvod.name))
            runAttemptCount < 3 -> Result.retry()
            else -> Result.failure(workDataOf(KLIC_DUVOD to duvod.name))
        }
    }

    companion object {
        const val TAG = "AktualizaceWorker"
        const val KLIC_VYNUTIT = "vynutit"
        const val KLIC_OBNOVENO_V = "obnovenoV"
        const val KLIC_DUVOD = "duvod"

        private val NEMA_SMYSL_OPAKOVAT =
            setOf(DuvodSelhani.CHYBA_POZADAVKU, DuvodSelhani.NEPLATNA_ODPOVED)
    }
}
