package cz.utb.meteodenik.ui.mesta

import android.content.Intent
import android.widget.Toast
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.CsvExport
import cz.utb.meteodenik.model.MestoSPocasim
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException

@Composable
fun TlacitkoExportCsv(mesta: List<MestoSPocasim>) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val nadpisNabidky = stringResource(R.string.export_chooser)
    val textChyby = stringResource(R.string.export_selhal)

    IconButton(onClick = {
        scope.launch {
            val uri = withContext(Dispatchers.IO) {
                try {
                    CsvExport.vytvorCsv(context, mesta)
                } catch (e: IOException) {
                    null
                }
            }
            if (uri == null) {
                Toast.makeText(context, textChyby, Toast.LENGTH_SHORT).show()
            } else {
                context.startActivity(
                    Intent.createChooser(CsvExport.sdilejIntent(uri), nadpisNabidky)
                )
            }
        }
    }) {
        Icon(
            painter = painterResource(R.drawable.ic_sdilet),
            contentDescription = stringResource(R.string.export_csv_popis)
        )
    }
}
