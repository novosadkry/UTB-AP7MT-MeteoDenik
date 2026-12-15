package cz.utb.meteodenik.data.local

data class MestoProProvider(
    val id: Int,
    val nazev: String,
    val sirka: Double,
    val delka: Double,
    val teplota: Double?
)
