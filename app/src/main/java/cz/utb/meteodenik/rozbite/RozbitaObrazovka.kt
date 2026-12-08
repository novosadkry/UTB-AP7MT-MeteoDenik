package cz.utb.meteodenik.rozbite
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
/** Pomocná obrazovka JEN pro cvičení 9.6 — je bez chyb, chyby jsou v RozbityViewModel.
 *  Texty záměrně nejsou ve strings.xml: po cvičení celý balíček rozbite smažete. */
@Composable
fun RozbitaObrazovka(viewModel: RozbityViewModel = viewModel()) {   // viewModel(), ne hiltViewModel()
    val stav by viewModel.stav.collectAsStateWithLifecycle()
    val context = LocalContext.current
    Column(modifier = Modifier.safeDrawingPadding().padding(16.dp)) {
        Button(onClick = { viewModel.nactiPredpoved() }) { Text("A: Načti předpověď") }
        Button(onClick = { viewModel.ulozNaPozadi() }) { Text("B: Ulož") }
        Button(onClick = { viewModel.dlouhyVypocet() }) { Text("C: Dlouhý výpočet") }
        Button(onClick = { viewModel.naplanuj(context) }) { Text("D: Naplánovat") }
        if (stav.nacitaSe) CircularProgressIndicator()
        Text(stav.vysledek)
        stav.chyba?.let { Text("Chyba: $it") }
    }
}
