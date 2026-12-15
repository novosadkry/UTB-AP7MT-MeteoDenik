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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import cz.utb.meteodenik.R
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.StavPocasi
import cz.utb.meteodenik.ui.textRes
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme

@Composable
fun DetailObrazovka(
    onZpet: () -> Unit,
    viewModel: DetailViewModel = hiltViewModel()
) {
    val stav by viewModel.uiState.collectAsStateWithLifecycle()
    val obrazekVm: ObrazekMestaViewModel = hiltViewModel()
    val mestoId = stav.mesto?.id

    DetailObsah(mesto = stav.mesto, pocasi = stav.pocasi, onZpet = onZpet) {
        if (mestoId != null) {
            val adresa by remember(mestoId) { obrazekVm.adresa(mestoId) }
                .collectAsStateWithLifecycle(initialValue = null)
            VyberObrazkuProMesto(
                ulozenaAdresa = adresa,
                onVybrano = { uri -> obrazekVm.uloz(mestoId, uri.toString()) }
            )
        }
    }
}

@Composable
private fun DetailObsah(
    mesto: Mesto?,
    pocasi: MeteoZaznam?,
    onZpet: () -> Unit,
    modifier: Modifier = Modifier,
    obrazek: @Composable () -> Unit = {}
) {
    Scaffold(modifier = modifier) { insety ->
        Column(modifier = Modifier.padding(insety).padding(16.dp)) {
            Text(
                text = mesto?.nazev ?: stringResource(R.string.mesto_nezname),
                style = MaterialTheme.typography.headlineMedium
            )
            if (mesto != null && pocasi == null) {
                Text(stringResource(R.string.teplota_chybi))
            }
            if (pocasi != null) {
                val formatCasu = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT)
                    .withLocale(LocalConfiguration.current.locales[0])
                Text(
                    text = stringResource(R.string.teplota_format, pocasi.teplotaC),
                    style = MaterialTheme.typography.displaySmall
                )
                Text(stringResource(pocasi.stav.textRes()), style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.detail_vlhkost, pocasi.vlhkostProcent))
                Text(stringResource(R.string.detail_vitr, pocasi.rychlostVetruKmH))
                Text(stringResource(R.string.detail_cas_mereni, pocasi.cas.format(formatCasu)))
            }
            obrazek()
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
        DetailObsah(
            mesto = Mesto(id = 2, nazev = "Brno", sirka = 49.1951, delka = 16.6068),
            pocasi = MeteoZaznam(
                cas = LocalDateTime.of(2026, 11, 24, 14, 15),
                teplotaC = 4.3,
                vlhkostProcent = 81,
                rychlostVetruKmH = 12.5,
                stav = StavPocasi.POLOJASNO
            ),
            onZpet = {}
        )
    }
}

@Preview(name = "Detail — neexistující město", showBackground = true)
@Composable
private fun DetailObsahNeznamePreview() {
    MeteoDenikTheme {
        DetailObsah(mesto = null, pocasi = null, onZpet = {})
    }
}
