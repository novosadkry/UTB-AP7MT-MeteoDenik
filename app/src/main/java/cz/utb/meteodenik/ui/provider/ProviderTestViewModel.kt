package cz.utb.meteodenik.ui.provider

import android.content.ContentUris
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.MestaKontrakt
import cz.utb.meteodenik.data.MestaProviderKlient
import cz.utb.meteodenik.data.MestoZProvideru
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface VysledekProvideru {
    data object Nic : VysledekProvideru
    data class Mesta(val mesta: List<MestoZProvideru>) : VysledekProvideru
    data class Chyba(val zprava: String) : VysledekProvideru
}

@HiltViewModel
class ProviderTestViewModel @Inject constructor(
    private val klient: MestaProviderKlient
) : ViewModel() {

    private val _vysledek = MutableStateFlow<VysledekProvideru>(VysledekProvideru.Nic)
    val vysledek: StateFlow<VysledekProvideru> = _vysledek.asStateFlow()

    init {
        Log.d("Provider", "Typ seznamu: ${klient.typ(MestaKontrakt.URI_MESTA)}")
        Log.d("Provider", "Typ města 3: ${klient.typ(ContentUris.withAppendedId(MestaKontrakt.URI_MESTA, 3L))}")
    }

    fun vsechnaMesta() = nacti(MestaKontrakt.URI_MESTA)

    fun mesto2() = nacti(ContentUris.withAppendedId(MestaKontrakt.URI_MESTA, 2L))

    fun neznamaCesta() = nacti(Uri.parse("content://${MestaKontrakt.AUTHORITY}/pocasi"))

    private fun nacti(uri: Uri) {
        viewModelScope.launch {
            _vysledek.value = try {
                VysledekProvideru.Mesta(klient.precti(uri))
            } catch (e: CancellationException) {
                throw e
            } catch (e: IllegalArgumentException) {
                VysledekProvideru.Chyba(e.message.orEmpty())
            }
        }
    }
}
