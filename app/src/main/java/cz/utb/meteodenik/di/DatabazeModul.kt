package cz.utb.meteodenik.di

import android.content.Context
import androidx.room.Room
import cz.utb.meteodenik.data.local.MeteoDatabaze
import cz.utb.meteodenik.data.local.MestoDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabazeModul {

    @Provides
    @Singleton
    fun poskytniDatabazi(@ApplicationContext context: Context): MeteoDatabaze =
        Room.databaseBuilder(context, MeteoDatabaze::class.java, "meteo.db")
            .fallbackToDestructiveMigration(dropAllTables = true) // jen pro vývoj, u uživatele by smazalo data
            .build()

    @Provides
    fun poskytniMestoDao(databaze: MeteoDatabaze): MestoDao = databaze.mestoDao()
}
