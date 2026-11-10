package cz.utb.meteodenik.ui.detail

import android.content.res.Configuration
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cz.utb.meteodenik.R
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme

@Composable
fun DetailObrazovka(
    onZpet: () -> Unit,
    viewModel: DetailViewModel = viewModel()
) {
    val stav by viewModel.uiState.collectAsStateWithLifecycle()

    DetailObsah(mesto = stav.mesto, onZpet = onZpet)
}

@Composable
private fun DetailObsah(
    mesto: Mesto?,
    onZpet: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(modifier = modifier) { insety ->
        Column(modifier = Modifier.padding(insety).padding(16.dp)) {
            Text(
                text = mesto?.nazev ?: stringResource(R.string.mesto_nezname),
                style = MaterialTheme.typography.headlineMedium
            )
            if (mesto != null) {
                Text(
                    text = if (mesto.teplotaC != null) {
                        stringResource(R.string.teplota_format, mesto.teplotaC)
                    } else {
                        stringResource(R.string.mesto_teplota_neznama)
                    },
                    style = MaterialTheme.typography.displaySmall
                )
            }
            Button(onClick = onZpet, modifier = Modifier.padding(top = 24.dp)) {
                Text(stringResource(R.string.zpet))
            }
        }
    }
}

@Preview(name = "Detail — světlý", showBackground = true)
@Preview(name = "Detail — tmavý", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DetailObsahPreview() {
    MeteoDenikTheme {
        DetailObsah(mesto = Mesto(id = 2, nazev = "Brno", teplotaC = 23.1), onZpet = {})
    }
}

@Preview(name = "Detail — bez teploty", showBackground = true)
@Composable
private fun DetailObsahBezTeplotyPreview() {
    MeteoDenikTheme {
        DetailObsah(mesto = Mesto(id = 4, nazev = "Otrokovice", teplotaC = null), onZpet = {})
    }
}

@Preview(name = "Detail — neexistující město", showBackground = true)
@Composable
private fun DetailObsahNeznamePreview() {
    MeteoDenikTheme {
        DetailObsah(mesto = null, onZpet = {})
    }
}
