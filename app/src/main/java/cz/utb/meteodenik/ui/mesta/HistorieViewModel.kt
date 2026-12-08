package cz.utb.meteodenik.ui.mesta

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.HistorieZdroj
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HistorieUiState(
    val nacitaSe: Boolean = false,
    val hodnoty: List<Double> = emptyList(),
    val chyba: String? = null
)

@HiltViewModel
class HistorieViewModel @Inject constructor(
    private val zdroj: HistorieZdroj
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistorieUiState())
    val uiState: StateFlow<HistorieUiState> = _uiState.asStateFlow()

    fun nactiHistorii() {
        viewModelScope.launch {
            _uiState.update { it.copy(nacitaSe = true, chyba = null) }
            Log.d("Vlakna", "nactiHistorii před voláním: ${Thread.currentThread().name}")
            try {
                val hodnoty = zdroj.tydenniHistorie("Zlín")
                _uiState.update { HistorieUiState(hodnoty = hodnoty) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { HistorieUiState(chyba = e.message) }
            }
            Log.d("Vlakna", "nactiHistorii po volání: ${Thread.currentThread().name}")
        }
    }
}
