package cz.utb.meteodenik.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface MestoDao {
    @Transaction
    @Query("SELECT * FROM mesta ORDER BY nazev")
    fun sledujMestaSMerenimi(): Flow<List<MestoSMerenimi>>

    @Query("SELECT * FROM mesta ORDER BY nazev")
    suspend fun nactiMesta(): List<MestoEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun vlozMesto(mesto: MestoEntity): Long

    @Upsert
    suspend fun ulozZaznam(zaznam: ZaznamEntity)

    @Delete
    suspend fun smazMesto(mesto: MestoEntity)
}
