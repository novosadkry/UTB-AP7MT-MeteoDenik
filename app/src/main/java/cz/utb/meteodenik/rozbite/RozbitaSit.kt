package cz.utb.meteodenik.rozbite

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.io.IOException

@Serializable
data class RozbitePredpovedDto(
    val latitude: Double,
    @SerialName("current_units") val jednotky: RozbiteJednotkyDto,
    val current: RozbiteAktualneDto
)

@Serializable
data class RozbiteJednotkyDto(
    @SerialName("temperature_2m") val teplota: String
)

@Serializable
data class RozbiteAktualneDto(
    val time: String,
    @SerialName("temperature_2m") val teplotaC: Double
)

interface RozbitaApi {
    @GET("v1/forecast")
    suspend fun aktualniPocasi(
        @Query("latitude") sirka: Double,
        @Query("longitude") delka: Double,
        @Query("current") promenne: String = "temperature_2m"
    ): RozbitePredpovedDto
}

object RozbitaSit {
    private val json = Json { ignoreUnknownKeys = true }

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.open-meteo.com/")
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    val api: RozbitaApi = retrofit.create(RozbitaApi::class.java)
}

sealed interface RozbityStav {
    data object Nacitam : RozbityStav
    data class Hotovo(val teplotaC: Double) : RozbityStav
    data object Chyba : RozbityStav
}

class RozbityViewModel : ViewModel() {

    private val _stav = MutableStateFlow<RozbityStav>(RozbityStav.Nacitam)
    val stav: StateFlow<RozbityStav> = _stav.asStateFlow()

    init {
        nacti()
    }

    fun nacti() {
        viewModelScope.launch {
            _stav.value = RozbityStav.Nacitam
            _stav.value = try {
                RozbityStav.Hotovo(RozbitaSit.api.aktualniPocasi(49.2265, 17.6683).current.teplotaC)
            } catch (e: CancellationException) {
                throw e
            } catch (e: IOException) {
                RozbityStav.Chyba
            } catch (e: HttpException) {
                RozbityStav.Chyba
            } catch (e: SerializationException) {
                RozbityStav.Chyba
            }
        }
    }
}

@Composable
fun RozbitaObrazovka(viewModel: RozbityViewModel = viewModel()) {
    val stav by viewModel.stav.collectAsStateWithLifecycle()

    Column(modifier = Modifier.padding(16.dp)) {
        when (val aktualni = stav) {
            RozbityStav.Nacitam -> CircularProgressIndicator()
            is RozbityStav.Hotovo -> Text("Zlín: ${aktualni.teplotaC} °C")
            RozbityStav.Chyba -> {
                Text("Předpověď se nepodařilo stáhnout.")
                Button(onClick = viewModel::nacti) { Text("Zkusit znovu") }
            }
        }
    }
}
