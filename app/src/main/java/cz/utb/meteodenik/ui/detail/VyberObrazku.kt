package cz.utb.meteodenik.ui.detail

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.ObrazekCteni

@Composable
fun VyberObrazkuProMesto(
    ulozenaAdresa: String?,
    onVybrano: (Uri) -> Unit
) {
    val context = LocalContext.current
    val vyber = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            // grant z výběru platí jen do restartu zařízení, tímto si ho systém zapíše natrvalo
            context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            onVybrano(uri)
        }
    }

    Column {
        Button(onClick = { vyber.launch(arrayOf("image/*")) }) {
            Text(stringResource(R.string.vyber_obrazek))
        }
        if (ulozenaAdresa != null) {
            NahledObrazku(uri = ulozenaAdresa.toUri())
        }
    }
}

@Composable
fun NahledObrazku(uri: Uri) {
    val context = LocalContext.current
    var bitmapa by remember(uri) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(uri) {
        bitmapa = try {
            ObrazekCteni.nactiBitmapu(context, uri)
        } catch (e: SecurityException) {
            Log.w("Obrazek", "Bez oprávnění k $uri", e)
            null
        }
    }

    bitmapa?.let {
        Image(
            bitmap = it.asImageBitmap(),
            contentDescription = stringResource(R.string.obrazek_mesta),
            modifier = Modifier.padding(top = 8.dp).heightIn(max = 200.dp)
        )
    }
}
