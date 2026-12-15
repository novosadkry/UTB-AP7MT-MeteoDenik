package cz.utb.meteodenik.ui.provider

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cz.utb.meteodenik.R

@Composable
fun ProviderTestObrazovka(viewModel: ProviderTestViewModel = hiltViewModel()) {
    val vysledek by viewModel.vysledek.collectAsStateWithLifecycle()

    Scaffold { insety ->
        Column(modifier = Modifier.padding(insety).padding(16.dp)) {
            Text(stringResource(R.string.provider_titulek), style = MaterialTheme.typography.headlineSmall)
            Button(onClick = viewModel::vsechnaMesta) { Text(stringResource(R.string.provider_vsechna)) }
            Button(onClick = viewModel::mesto2) { Text(stringResource(R.string.provider_mesto_2)) }
            Button(onClick = viewModel::neznamaCesta) { Text(stringResource(R.string.provider_neznama)) }
            when (val v = vysledek) {
                VysledekProvideru.Nic -> Unit
                is VysledekProvideru.Chyba -> Text(v.zprava)
                is VysledekProvideru.Mesta -> v.mesta.forEach { m ->
                    Text(
                        if (m.teplota == null) stringResource(R.string.provider_radek_bez, m.id, m.nazev)
                        else stringResource(R.string.provider_radek, m.id, m.nazev, m.teplota)
                    )
                }
            }
        }
    }
}
