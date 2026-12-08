package cz.utb.meteodenik.ui.mesta

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.data.MeteoRepository
import cz.utb.meteodenik.data.VysledekSite
import cz.utb.meteodenik.data.nastaveni.JednotkaTeploty
import cz.utb.meteodenik.data.nastaveni.Nastaveni
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MestaViewModel @Inject constructor(
    private val repository: MeteoRepository,
    private val nastaveni: Nastaveni
) : ViewModel() {

    private data class StavAkce(
        val nacitaSe: Boolean = false,
        val chyba: DuvodSelhani? = null,
        val mestoNenalezeno: Boolean = false
    )

    private val stavAkce = MutableStateFlow(StavAkce())

    val uiState: StateFlow<MestaUiState> = combine(
        repository.sledujMesta(),
        nastaveni.jednotka,
        stavAkce
    ) { mesta, jednotka, akce ->
        MestaUiState(
            mesta = mesta,
            jednotka = jednotka,
            nacitaSe = akce.nacitaSe,
            chyba = akce.chyba,
            mestoNenalezeno = akce.mestoNenalezeno
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MestaUiState(nacitaSe = true)
    )

    init {
        obnov()
    }

    fun obnov(vynutit: Boolean = false) {
        viewModelScope.launch {
            stavAkce.update { it.copy(nacitaSe = true, chyba = null) }
            val chyba = repository.obnovPocasi(vynutit)
            stavAkce.update { it.copy(nacitaSe = false, chyba = chyba) }
        }
    }

    fun pridejMesto(nazev: String) {
        val dotaz = nazev.trim()
        if (dotaz.isEmpty()) return
        viewModelScope.launch {
            stavAkce.update { it.copy(nacitaSe = true, chyba = null, mestoNenalezeno = false) }
            when (val vysledek = repository.najdiMesta(dotaz)) {
                is VysledekSite.Uspech -> {
                    val nalezene = vysledek.data.firstOrNull()
                    if (nalezene == null) {
                        stavAkce.update { it.copy(nacitaSe = false, mestoNenalezeno = true) }
                    } else {
                        repository.pridejMesto(nalezene)
                        val chyba = repository.obnovPocasi()
                        stavAkce.update { it.copy(nacitaSe = false, chyba = chyba) }
                    }
                }
                is VysledekSite.Selhani ->
                    stavAkce.update { it.copy(nacitaSe = false, chyba = vysledek.duvod) }
            }
        }
    }

    fun prepniJednotku() {
        viewModelScope.launch {
            val nova = if (uiState.value.jednotka == JednotkaTeploty.CELSIUS)
                JednotkaTeploty.FAHRENHEIT else JednotkaTeploty.CELSIUS
            nastaveni.nastavJednotku(nova)
        }
    }

    override fun onCleared() {
        super.onCleared()
        Log.d("Stav", "MestaViewModel onCleared")
    }
}
