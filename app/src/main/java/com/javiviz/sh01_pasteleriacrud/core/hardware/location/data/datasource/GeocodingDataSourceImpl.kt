package com.javiviz.sh01_pasteleriacrud.core.hardware.location.data.datasource

import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.os.Build
import com.javiviz.sh01_pasteleriacrud.core.hardware.location.domain.model.SugerenciaDireccion
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.Locale
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import kotlin.coroutines.resume

/**
 * Autocompletado de direcciones tipo Maps/Didi y geocodificación inversa (GPS -> dirección legible).
 * Usa Photon (OpenStreetMap) con cliente HTTP dedicado SIN AuthInterceptor (no expone el JWT)
 * y Android `Geocoder` nativo como soporte/respaldo.
 */
class GeocodingDataSourceImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val json: Json
) : GeocodingDataSource {

    /** Cliente aislado sin AuthInterceptor para servicios públicos de mapas. */
    private val publicHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(6, TimeUnit.SECONDS)
            .readTimeout(6, TimeUnit.SECONDS)
            .build()
    }

    override suspend fun buscarDirecciones(
        consulta: String,
        latBias: Double?,
        lngBias: Double?
    ): Result<List<SugerenciaDireccion>> = withContext(Dispatchers.IO) {
        val limpia = consulta.trim()
        if (limpia.length < 3) return@withContext Result.success(emptyList())

        try {
            val photon = buscarEnPhoton(limpia, latBias, lngBias)
            if (photon.isNotEmpty()) {
                return@withContext Result.success(photon)
            }
            val nativo = buscarEnGeocoderNativo(limpia)
            Result.success(nativo)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            val nativo = runCatching { buscarEnGeocoderNativo(limpia) }.getOrDefault(emptyList())
            Result.success(nativo)
        }
    }

    override suspend fun obtenerDireccionDeCoordenadas(
        latitud: Double,
        longitud: Double
    ): Result<String?> = withContext(Dispatchers.IO) {
        try {
            val nativa = reverseGeocoderNativo(latitud, longitud)
            if (!nativa.isNullOrBlank()) {
                return@withContext Result.success(nativa)
            }
            val photon = reverseEnPhoton(latitud, longitud)
            Result.success(photon)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            val photon = runCatching { reverseEnPhoton(latitud, longitud) }.getOrNull()
            Result.success(photon)
        }
    }

    private fun buscarEnPhoton(
        consulta: String,
        latBias: Double?,
        lngBias: Double?
    ): List<SugerenciaDireccion> {
        val urlBuilder = "https://photon.komoot.io/api/".toHttpUrl().newBuilder()
            .addQueryParameter("q", consulta)
            .addQueryParameter("limit", "6")
        if (latBias != null && lngBias != null) {
            urlBuilder.addQueryParameter("lat", latBias.toString())
            urlBuilder.addQueryParameter("lon", lngBias.toString())
        }

        val request = Request.Builder()
            .url(urlBuilder.build())
            .header("User-Agent", USER_AGENT)
            .build()

        val cuerpo = publicHttpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return emptyList()
            response.body?.string() ?: return emptyList()
        }

        val parsed = json.decodeFromString(PhotonResponseDto.serializer(), cuerpo)
        return parsed.features
            .mapNotNull { it.aSugerencia() }
            .distinctBy { it.direccionCompleta.lowercase() }
            .take(5)
    }

    private fun reverseEnPhoton(latitud: Double, longitud: Double): String? {
        val url = "https://photon.komoot.io/reverse".toHttpUrl().newBuilder()
            .addQueryParameter("lat", latitud.toString())
            .addQueryParameter("lon", longitud.toString())
            .build()

        val request = Request.Builder()
            .url(url)
            .header("User-Agent", USER_AGENT)
            .build()

        val cuerpo = publicHttpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return null
            response.body?.string() ?: return null
        }

        val parsed = json.decodeFromString(PhotonResponseDto.serializer(), cuerpo)
        return parsed.features.firstOrNull()?.aSugerencia()?.direccionCompleta
    }

    private suspend fun buscarEnGeocoderNativo(consulta: String): List<SugerenciaDireccion> {
        if (!Geocoder.isPresent()) return emptyList()
        val geocoder = Geocoder(context, Locale.forLanguageTag("es-MX"))
        val direcciones = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            suspendCancellableCoroutine { cont ->
                geocoder.getFromLocationName(consulta, 5, object : Geocoder.GeocodeListener {
                    override fun onGeocode(addresses: MutableList<Address>) {
                        if (cont.isActive) cont.resume(addresses)
                    }

                    override fun onError(errorMessage: String?) {
                        if (cont.isActive) cont.resume(emptyList())
                    }
                })
            }
        } else {
            @Suppress("DEPRECATION")
            geocoder.getFromLocationName(consulta, 5).orEmpty()
        }

        return direcciones
            .filter { it.hasLatitude() && it.hasLongitude() }
            .mapNotNull { it.aSugerencia() }
            .distinctBy { it.direccionCompleta.lowercase() }
    }

    private suspend fun reverseGeocoderNativo(latitud: Double, longitud: Double): String? {
        if (!Geocoder.isPresent()) return null
        val geocoder = Geocoder(context, Locale.forLanguageTag("es-MX"))
        val direcciones = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            suspendCancellableCoroutine { cont ->
                geocoder.getFromLocation(latitud, longitud, 1, object : Geocoder.GeocodeListener {
                    override fun onGeocode(addresses: MutableList<Address>) {
                        if (cont.isActive) cont.resume(addresses)
                    }

                    override fun onError(errorMessage: String?) {
                        if (cont.isActive) cont.resume(emptyList())
                    }
                })
            }
        } else {
            @Suppress("DEPRECATION")
            geocoder.getFromLocation(latitud, longitud, 1).orEmpty()
        }

        val primera = direcciones.firstOrNull() ?: return null
        return primera.aSugerencia()?.direccionCompleta
    }

    private fun Address.aSugerencia(): SugerenciaDireccion? {
        val calleYNumero = listOfNotNull(thoroughfare, subThoroughfare)
            .filter { it.isNotBlank() }
            .joinToString(" ")
        val titulo = calleYNumero.ifBlank {
            featureName?.takeIf { it.isNotBlank() }
                ?: getAddressLine(0)?.substringBefore(',')?.trim()
                ?: return null
        }
        val subtitulo = listOfNotNull(subLocality, locality, adminArea)
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.equals(titulo, ignoreCase = true) }
            .distinct()
            .joinToString(", ")

        val completa = listOf(titulo, subtitulo)
            .filter { it.isNotBlank() }
            .joinToString(", ")
            .take(200)

        return SugerenciaDireccion(
            titulo = titulo,
            subtitulo = subtitulo,
            direccionCompleta = completa,
            latitud = latitude,
            longitud = longitude
        )
    }

    @Serializable
    private data class PhotonResponseDto(
        val features: List<PhotonFeatureDto> = emptyList()
    )

    @Serializable
    private data class PhotonFeatureDto(
        val geometry: PhotonGeometryDto? = null,
        val properties: PhotonPropertiesDto? = null
    ) {
        fun aSugerencia(): SugerenciaDireccion? {
            val coords = geometry?.coordinates ?: return null
            if (coords.size < 2) return null
            val lon = coords[0]
            val lat = coords[1]
            val props = properties ?: return null

            val calleYNum = listOfNotNull(props.street, props.housenumber)
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .joinToString(" ")
            val titulo = when {
                !props.name.isNullOrBlank() && calleYNum.isNotBlank() &&
                    !props.name.equals(calleYNum, ignoreCase = true) -> "${props.name.trim()}, $calleYNum"
                calleYNum.isNotBlank() -> calleYNum
                !props.name.isNullOrBlank() -> props.name.trim()
                else -> return null
            }

            val subtitulo = listOfNotNull(props.district, props.city, props.state)
                .map { it.trim() }
                .filter { it.isNotEmpty() && !it.equals(titulo, ignoreCase = true) }
                .distinct()
                .joinToString(", ")

            val completa = listOf(titulo, subtitulo)
                .filter { it.isNotBlank() }
                .joinToString(", ")
                .take(200)

            return SugerenciaDireccion(
                titulo = titulo,
                subtitulo = subtitulo,
                direccionCompleta = completa,
                latitud = lat,
                longitud = lon
            )
        }
    }

    @Serializable
    private data class PhotonGeometryDto(
        val coordinates: List<Double> = emptyList()
    )

    @Serializable
    private data class PhotonPropertiesDto(
        val name: String? = null,
        val street: String? = null,
        val housenumber: String? = null,
        val district: String? = null,
        val city: String? = null,
        val state: String? = null
    )

    private companion object {
        const val USER_AGENT = "SH01PasteleriaCRUD-Android/1.0"
    }
}
