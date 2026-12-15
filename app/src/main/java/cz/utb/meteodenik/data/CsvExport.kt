package cz.utb.meteodenik.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import cz.utb.meteodenik.model.MestoSPocasim
import java.io.File

object CsvExport {
    private const val JMENO_SOUBORU = "meteodenik.csv"
    private const val PODSLOZKA = "export"
    private const val ODDELOVAC = ';'

    fun vytvorCsv(context: Context, mesta: List<MestoSPocasim>): Uri {
        val slozka = File(context.filesDir, PODSLOZKA).apply { mkdirs() }
        val soubor = File(slozka, JMENO_SOUBORU)
        soubor.bufferedWriter(Charsets.UTF_8).use { out ->
            out.write("\uFEFF") // BOM, jinak český Excel přečte UTF-8 jako Windows-1250
            out.write("id${ODDELOVAC}mesto${ODDELOVAC}teplota\n")
            mesta.forEach { (mesto, pocasi) ->
                val teplota = pocasi?.teplotaC?.toString()?.replace('.', ',') ?: ""
                out.write("${mesto.id}$ODDELOVAC${csv(mesto.nazev)}$ODDELOVAC$teplota\n")
            }
        }
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", soubor)
    }

    private fun csv(hodnota: String): String = "\"" + hodnota.replace("\"", "\"\"") + "\""

    fun sdilejIntent(uri: Uri): Intent =
        Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
}
