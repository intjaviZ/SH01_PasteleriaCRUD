package com.javiviz.sh01_pasteleriacrud.core.hardware.imagen.data.datasource

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import androidx.core.graphics.scale
import androidx.core.net.toUri
import com.javiviz.sh01_pasteleriacrud.core.hardware.imagen.domain.model.ImagenLocal
import com.javiviz.sh01_pasteleriacrud.core.model.DomainError
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import javax.inject.Inject
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Lee una imagen seleccionada desde Android Photo Picker / galería mediante `ContentResolver`,
 * valida el MIME permitido y comprime/redimensiona automáticamente cuando supera `tamanoMaximoBytes`.
 */
class ContentResolverImagenDataSource @Inject constructor(
    @param:ApplicationContext private val context: Context
) : ImagenLocalDataSource {

    override suspend fun leerYComprimir(
        uriString: String,
        formatosPermitidos: List<String>,
        tamanoMaximoBytes: Long
    ): Result<ImagenLocal> = withContext(Dispatchers.IO) {
        try {
            val uri = uriString.toUri()
            val formatosNormalizados = formatosPermitidos.map { normalizarMime(it) }.toSet()
            val nombreOriginal = obtenerNombreArchivo(uri)
            val mimeDetectado = detectarMime(uri, nombreOriginal)
                ?: return@withContext Result.failure(DomainError.FormatoImagenNoSoportado)

            if (mimeDetectado !in formatosNormalizados) {
                return@withContext Result.failure(DomainError.FormatoImagenNoSoportado)
            }

            val bytesOriginales = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: return@withContext Result.failure(
                    DomainError.Desconocido("No se pudo leer la imagen seleccionada.")
                )

            if (bytesOriginales.isEmpty()) {
                return@withContext Result.failure(
                    DomainError.Desconocido("El archivo seleccionado está vacío.")
                )
            }

            val nombreSeguro = asegurarNombreConExtension(nombreOriginal, mimeDetectado)

            if (bytesOriginales.size.toLong() <= tamanoMaximoBytes) {
                return@withContext Result.success(
                    ImagenLocal(
                        bytes = bytesOriginales,
                        nombreArchivo = nombreSeguro,
                        tipoMime = mimeDetectado,
                        tamanoBytes = bytesOriginales.size.toLong()
                    )
                )
            }

            comprimirHastaLimite(
                bytesOriginales = bytesOriginales,
                nombreOriginal = nombreSeguro,
                mimeOriginal = mimeDetectado,
                formatosPermitidos = formatosNormalizados,
                tamanoMaximoBytes = tamanoMaximoBytes
            )
        } catch (e: CancellationException) {
            throw e
        } catch (_: SecurityException) {
            Result.failure(DomainError.SinPermiso)
        } catch (_: Exception) {
            Result.failure(DomainError.Desconocido("No se pudo procesar la imagen seleccionada."))
        }
    }

    private fun comprimirHastaLimite(
        bytesOriginales: ByteArray,
        nombreOriginal: String,
        mimeOriginal: String,
        formatosPermitidos: Set<String>,
        tamanoMaximoBytes: Long
    ): Result<ImagenLocal> {
        val (formatoDestino, mimeDestino) = elegirFormatoCompresion(mimeOriginal, formatosPermitidos)
        val dimensionesObjetivo = listOf(1920, 1440, 1080, 800)
        val calidades = listOf(88, 78, 68, 56, 44)

        for (maxDim in dimensionesObjetivo) {
            val bitmap = decodificarRedimensionado(bytesOriginales, maxDim)
                ?: return Result.failure(DomainError.FormatoImagenNoSoportado)
            try {
                for (calidad in calidades) {
                    val resultado = comprimirBitmap(bitmap, formatoDestino, calidad)
                    if (resultado.size.toLong() <= tamanoMaximoBytes) {
                        return Result.success(
                            ImagenLocal(
                                bytes = resultado,
                                nombreArchivo = asegurarNombreConExtension(nombreOriginal, mimeDestino),
                                tipoMime = mimeDestino,
                                tamanoBytes = resultado.size.toLong()
                            )
                        )
                    }
                    // PNG ignora el parámetro de calidad; pasar directo a una dimensión menor.
                    if (formatoDestino == Bitmap.CompressFormat.PNG) break
                }
            } finally {
                bitmap.recycle()
            }
        }

        return Result.failure(DomainError.ImagenDemasiadoGrande)
    }

    private fun decodificarRedimensionado(bytes: ByteArray, maxDimension: Int): Bitmap? {
        val optsBounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, optsBounds)
        if (optsBounds.outWidth <= 0 || optsBounds.outHeight <= 0) return null

        val sampleSize = calcularInSampleSize(optsBounds.outWidth, optsBounds.outHeight, maxDimension)
        val optsDecode = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val decodificado = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, optsDecode) ?: return null

        val mayorLado = max(decodificado.width, decodificado.height)
        if (mayorLado <= maxDimension) return decodificado

        val escala = maxDimension.toFloat() / mayorLado.toFloat()
        val nuevoAncho = (decodificado.width * escala).roundToInt().coerceAtLeast(1)
        val nuevoAlto = (decodificado.height * escala).roundToInt().coerceAtLeast(1)
        val escalado = decodificado.scale(nuevoAncho, nuevoAlto)
        if (escalado !== decodificado) {
            decodificado.recycle()
        }
        return escalado
    }

    private fun calcularInSampleSize(ancho: Int, alto: Int, maxDimension: Int): Int {
        var sample = 1
        while ((ancho / (sample * 2)) >= maxDimension || (alto / (sample * 2)) >= maxDimension) {
            sample *= 2
        }
        return sample
    }

    private fun comprimirBitmap(
        bitmap: Bitmap,
        formato: Bitmap.CompressFormat,
        calidad: Int
    ): ByteArray {
        val output = ByteArrayOutputStream()
        bitmap.compress(formato, calidad, output)
        return output.toByteArray()
    }

    private fun elegirFormatoCompresion(
        mimeOriginal: String,
        formatosPermitidos: Set<String>
    ): Pair<Bitmap.CompressFormat, String> {
        if (mimeOriginal == MIME_WEBP && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            return Bitmap.CompressFormat.WEBP_LOSSY to MIME_WEBP
        }
        if (MIME_JPEG in formatosPermitidos) {
            return Bitmap.CompressFormat.JPEG to MIME_JPEG
        }
        if (mimeOriginal == MIME_PNG) {
            return Bitmap.CompressFormat.PNG to MIME_PNG
        }
        return Bitmap.CompressFormat.JPEG to MIME_JPEG
    }

    private fun detectarMime(uri: Uri, nombreArchivo: String?): String? {
        val mimeResolver = context.contentResolver.getType(uri)?.let(::normalizarMime)
        if (!mimeResolver.isNullOrBlank()) return mimeResolver

        val extension = nombreArchivo?.substringAfterLast('.', "")?.lowercase().orEmpty()
        return when (extension) {
            "jpg", "jpeg" -> MIME_JPEG
            "png" -> MIME_PNG
            "webp" -> MIME_WEBP
            else -> null
        }
    }

    private fun obtenerNombreArchivo(uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) cursor.getString(idx) else null
                } else {
                    null
                }
            }
        }.getOrNull()
    }

    private fun asegurarNombreConExtension(nombre: String?, mime: String): String {
        val ext = when (mime) {
            MIME_PNG -> "png"
            MIME_WEBP -> "webp"
            else -> "jpg"
        }
        val base = nombre?.trim()?.takeIf { it.isNotEmpty() }?.substringBeforeLast('.') ?: "imagen"
        return "$base.$ext"
    }

    private fun normalizarMime(mime: String): String = when (mime.trim().lowercase()) {
        "image/jpg" -> MIME_JPEG
        else -> mime.trim().lowercase()
    }

    private companion object {
        const val MIME_JPEG = "image/jpeg"
        const val MIME_PNG = "image/png"
        const val MIME_WEBP = "image/webp"
    }
}
