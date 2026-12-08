package cz.utb.meteodenik.ui.mesta

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.nastaveni.JednotkaTeploty
import cz.utb.meteodenik.model.MestoSPocasim
import cz.utb.meteodenik.ui.textRes

@Composable
fun MestoKarta(radek: MestoSPocasim, jednotka: JednotkaTeploty, modifier: Modifier = Modifier) {
    Card(modifier = modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = radek.mesto.nazev, style = MaterialTheme.typography.titleMedium)
            val pocasi = radek.pocasi
            if (pocasi == null) {
                Text(stringResource(R.string.teplota_chybi))
            } else {
                Teplota(stupneC = pocasi.teplotaC, jednotka = jednotka)
                Text(stringResource(pocasi.stav.textRes()), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
