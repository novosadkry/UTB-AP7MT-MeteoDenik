package cz.utb.meteodenik.ui.mesta

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import cz.utb.meteodenik.R
import cz.utb.meteodenik.prace.Planovac

@Composable
fun SeznamMestObrazovka(
    onMestoKliknuto: (Int) -> Unit,
    onProviderTest: () -> Unit,
    viewModel: MestaViewModel = hiltViewModel()
) {
    val stav by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Scaffold { insety ->
        Column(modifier = Modifier.padding(insety)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.mesta_titulek),
                    style = MaterialTheme.typography.headlineSmall
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TlacitkoExportCsv(mesta = stav.mesta)
                    TextButton(onClick = viewModel::prepniJednotku) {
                        Text(stringResource(R.string.prepnout_jednotky))
                    }
                    TextButton(onClick = { viewModel.obnov(vynutit = true) }) {
                        Text(stringResource(R.string.akce_obnovit))
                    }
                }
            }
            FlowRow(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(onClick = { Planovac.naplanujDenniAktualizaci(context) }) {
                    Text(stringResource(R.string.akce_naplanovat_aktualizaci))
                }
                Button(onClick = { Planovac.aktualizujHned(context) }) {
                    Text(stringResource(R.string.akce_aktualizovat_hned))
                }
                TextButton(onClick = onProviderTest) {
                    Text(stringResource(R.string.provider_titulek))
                }
            }
            PridatMesto(
                jeChyba = stav.mestoNenalezeno,
                onPridat = viewModel::pridejMesto,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            HistorieSekce()
            SeznamMestObsah(
                stav = stav,
                onZkusitZnovu = { viewModel.obnov(vynutit = true) },
                onMestoKliknuto = onMestoKliknuto
            )
        }
    }
}

@Composable
private fun PridatMesto(
    jeChyba: Boolean,
    onPridat: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var nazev by rememberSaveable { mutableStateOf("") }

    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(
            value = nazev,
            onValueChange = { nazev = it },
            label = { Text(stringResource(R.string.mesto_pole_label)) },
            singleLine = true,
            isError = jeChyba,
            supportingText = if (jeChyba) {
                { Text(stringResource(R.string.mesto_nenalezeno)) }
            } else null,
            modifier = Modifier.weight(1f)
        )
        Button(
            onClick = {
                onPridat(nazev)
                nazev = ""
            },
            enabled = nazev.isNotBlank(),
            modifier = Modifier.padding(start = 12.dp)
        ) {
            Text(stringResource(R.string.mesto_pridat))
        }
    }
}
