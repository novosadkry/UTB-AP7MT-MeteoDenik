package cz.utb.meteodenik.data.local

import androidx.room.Embedded
import androidx.room.Relation

data class MestoSMerenimi(
    @Embedded val mesto: MestoEntity,
    @Relation(parentColumn = "id", entityColumn = "mesto_id")
    val mereni: List<ZaznamEntity>
)
