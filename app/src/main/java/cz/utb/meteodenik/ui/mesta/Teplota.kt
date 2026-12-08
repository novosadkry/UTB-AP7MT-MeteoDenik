package cz.utb.meteodenik.ui.mesta

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.nastaveni.JednotkaTeploty

@Composable
fun Teplota(stupneC: Double, jednotka: JednotkaTeploty, modifier: Modifier = Modifier) {
    val hodnota = when (jednotka) {
        JednotkaTeploty.CELSIUS -> stupneC
        JednotkaTeploty.FAHRENHEIT -> stupneC * 9.0 / 5.0 + 32.0
    }
    val symbol = if (jednotka == JednotkaTeploty.CELSIUS) "°C" else "°F"
    Text(text = stringResource(R.string.teplota_s_jednotkou, hodnota, symbol), modifier = modifier)
}
