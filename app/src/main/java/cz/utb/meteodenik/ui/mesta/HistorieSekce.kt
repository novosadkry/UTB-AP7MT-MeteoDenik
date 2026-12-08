package cz.utb.meteodenik.ui.mesta

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.work.WorkManager
import cz.utb.meteodenik.R
import cz.utb.meteodenik.prace.Planovac

@Composable
fun HistorieSekce(
    modifier: Modifier = Modifier,
    viewModel: HistorieViewModel = hiltViewModel()
) {
    val stav by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val ulohy by remember(context) {
        WorkManager.getInstance(context).getWorkInfosForUniqueWorkFlow(Planovac.JMENO_HISTORIE)
    }.collectAsStateWithLifecycle(initialValue = emptyList())

    Column(modifier = modifier.padding(horizontal = 16.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = viewModel::nactiHistorii, enabled = !stav.nacitaSe) {
                Text(stringResource(R.string.historie_nacti))
            }
            Button(onClick = { Planovac.naplanujHistorii(context, "Zlín") }) {
                Text(stringResource(R.string.historie_naplanovat))
            }
        }
        ulohy.firstOrNull()?.let { uloha ->
            Text(stringResource(R.string.historie_stav_ulohy, uloha.state.name))
        }
        when {
            stav.nacitaSe -> LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            stav.chyba != null -> Text(stringResource(R.string.historie_chyba, stav.chyba.orEmpty()))
            stav.hodnoty.isNotEmpty() -> Text(
                stav.hodnoty.map { stringResource(R.string.teplota_format, it) }.joinToString(" · ")
            )
        }
    }
}
