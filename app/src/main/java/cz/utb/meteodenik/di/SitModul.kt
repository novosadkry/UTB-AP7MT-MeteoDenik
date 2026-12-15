package cz.utb.meteodenik.di

import cz.utb.meteodenik.BuildConfig
import cz.utb.meteodenik.data.remote.GeoApi
import cz.utb.meteodenik.data.remote.MeteoApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SitModul {

    private const val URL_PREDPOVED = "https://api.open-meteo.com/"
    private const val URL_GEOKODOVANI = "https://geocoding-api.open-meteo.com/"

    @Provides
    @Singleton
    fun poskytniJson(): Json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    @Provides
    @Singleton
    fun poskytniKlienta(): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .addInterceptor { retez ->
            // Open-Meteo klíč nepotřebuje; hlavička jen ukazuje, jak se klíč z local.properties dostane do požadavku.
            val pozadavek = retez.request().newBuilder().apply {
                if (BuildConfig.METEO_API_KLIC.isNotBlank()) header("X-Api-Klic", BuildConfig.METEO_API_KLIC)
            }.build()
            retez.proceed(pozadavek)
        }
        .apply {
            if (BuildConfig.DEBUG) {
                addInterceptor(HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.BODY
                    redactHeader("X-Api-Klic")
                })
            }
        }
        .build()

    @Provides
    @Singleton
    @Named("predpoved")
    fun poskytniRetrofitPredpoved(klient: OkHttpClient, json: Json): Retrofit =
        Retrofit.Builder()
            .baseUrl(URL_PREDPOVED)
            .client(klient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()

    @Provides
    @Singleton
    @Named("geokodovani")
    fun poskytniRetrofitGeo(klient: OkHttpClient, json: Json): Retrofit =
        Retrofit.Builder()
            .baseUrl(URL_GEOKODOVANI)
            .client(klient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()

    @Provides
    @Singleton
    fun poskytniMeteoApi(@Named("predpoved") retrofit: Retrofit): MeteoApi =
        retrofit.create(MeteoApi::class.java)

    @Provides
    @Singleton
    fun poskytniGeoApi(@Named("geokodovani") retrofit: Retrofit): GeoApi =
        retrofit.create(GeoApi::class.java)
}
