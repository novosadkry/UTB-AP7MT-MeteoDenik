package cz.utb.meteodenik.data

import cz.utb.meteodenik.data.local.MestoDao
import cz.utb.meteodenik.data.local.MestoEntity
import cz.utb.meteodenik.data.local.ZaznamEntity
import cz.utb.meteodenik.data.local.doDomeny
import cz.utb.meteodenik.data.remote.GeoApi
import cz.utb.meteodenik.data.remote.MeteoApi
import cz.utb.meteodenik.data.remote.toDomain
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MestoSPocasim
import cz.utb.meteodenik.model.NalezeneMesto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MeteoRepositoryImpl @Inject constructor(
    private val dao: MestoDao,
    private val meteoApi: MeteoApi,
    private val geoApi: GeoApi
) : MeteoRepository {

    override fun sledujMesta(): Flow<List<MestoSPocasim>> =
        dao.sledujMestaSMerenimi().map { radky -> radky.map { it.doDomeny() } }

    override suspend fun obnovPocasi(vynutit: Boolean): DuvodSelhani? {
        if (dao.nactiMesta().isEmpty()) { // DOČASNĚ – dokud nemáte přidávání měst
            dao.vlozMesto(MestoEntity(nazev = "Zlín", sirka = 49.2265, delka = 17.6683))
        }
        var prvniChyba: DuvodSelhani? = null
        for (mesto in dao.nactiMesta()) {
            when (val v = bezpecneVolani {
                meteoApi.aktualniPocasi(sirka = mesto.sirka, delka = mesto.delka)
            }) {
                is VysledekSite.Uspech -> {
                    val z = v.data.toDomain()
                    dao.ulozZaznam(
                        ZaznamEntity(
                            mestoId = mesto.id,
                            zmerenoV = z.cas,
                            teplotaC = z.teplotaC,
                            vlhkostProcent = z.vlhkostProcent,
                            rychlostVetruKmH = z.rychlostVetruKmH,
                            kodStavu = z.stav.name
                        )
                    )
                }
                is VysledekSite.Selhani ->
                    if (prvniChyba == null) prvniChyba = v.duvod
            }
        }
        return prvniChyba
    }

    override suspend fun pridejMesto(nalezene: NalezeneMesto) {
        dao.vlozMesto(MestoEntity(nazev = nalezene.nazev, sirka = nalezene.sirka, delka = nalezene.delka))
    }

    override suspend fun smazMesto(mesto: Mesto) =
        dao.smazMesto(MestoEntity(mesto.id, mesto.nazev, mesto.sirka, mesto.delka))

    override suspend fun najdiMesta(dotaz: String): VysledekSite<List<NalezeneMesto>> =
        bezpecneVolani { geoApi.najdiMesta(nazev = dotaz).results.map { it.toDomain() } }
}
