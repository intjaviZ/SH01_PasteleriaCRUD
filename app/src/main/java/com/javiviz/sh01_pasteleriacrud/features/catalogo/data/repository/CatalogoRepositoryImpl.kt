package com.javiviz.sh01_pasteleriacrud.features.catalogo.data.repository

import com.javiviz.sh01_pasteleriacrud.core.model.DomainError
import com.javiviz.sh01_pasteleriacrud.features.catalogo.data.datasource.CatalogoLocalDataSource
import com.javiviz.sh01_pasteleriacrud.features.catalogo.data.datasource.CatalogoRemoteDataSource
import com.javiviz.sh01_pasteleriacrud.features.catalogo.data.mapper.toConfiguracionTamanos
import com.javiviz.sh01_pasteleriacrud.features.catalogo.data.mapper.toPastelCatalogo
import com.javiviz.sh01_pasteleriacrud.features.catalogo.data.mapper.toRelleno
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.CatalogoCompleto
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.ConfiguracionTamanos
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.PastelCatalogo
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.Relleno
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.repository.CatalogoRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import javax.inject.Inject

/**
 * Estrategia network-first con fallback a caché local (Room):
 *  - Con red: devuelve datos frescos y actualiza la base local.
 *  - Sin conexión: devuelve el último caché guardado y marca `desdeCache = true`.
 */
class CatalogoRepositoryImpl @Inject constructor(
    private val remoteDataSource: CatalogoRemoteDataSource,
    private val localDataSource: CatalogoLocalDataSource
) : CatalogoRepository {

    override suspend fun obtenerPasteles(): Result<List<PastelCatalogo>> =
        cargarPastelesConOrigen().map { it.datos }

    override suspend fun obtenerRellenos(): Result<List<Relleno>> =
        cargarRellenosConOrigen().map { it.datos }

    override suspend fun obtenerConfiguracionTamanos(): Result<ConfiguracionTamanos> =
        cargarConfiguracionConOrigen().map { it.datos }

    override suspend fun obtenerCatalogoCompleto(): Result<CatalogoCompleto> = coroutineScope {
        val pastelesDeferred = async { cargarPastelesConOrigen() }
        val rellenosDeferred = async { cargarRellenosConOrigen() }
        val configDeferred = async { cargarConfiguracionConOrigen() }

        val resPasteles = pastelesDeferred.await()
        val resRellenos = rellenosDeferred.await()
        val resConfig = configDeferred.await()

        val errores = listOfNotNull(
            resPasteles.exceptionOrNull(),
            resRellenos.exceptionOrNull(),
            resConfig.exceptionOrNull()
        )

        val errorNoConexion = errores.firstOrNull { it !is DomainError.SinConexion }
        if (errorNoConexion != null) {
            return@coroutineScope Result.failure(errorNoConexion)
        }

        val pasteles = resPasteles.getOrNull()?.datos.orEmpty()
        val rellenos = resRellenos.getOrNull()?.datos.orEmpty()
        val config = resConfig.getOrNull()?.datos

        val hayDatosDisponibles = pasteles.isNotEmpty() || rellenos.isNotEmpty() || config != null
        if (errores.isNotEmpty() && !hayDatosDisponibles) {
            return@coroutineScope Result.failure(errores.first())
        }

        val desdeCache = errores.isNotEmpty() ||
            listOfNotNull(resPasteles.getOrNull(), resRellenos.getOrNull(), resConfig.getOrNull())
                .any { it.desdeCache }

        Result.success(
            CatalogoCompleto(
                pasteles = pasteles,
                rellenos = rellenos,
                config = config,
                desdeCache = desdeCache
            )
        )
    }

    private suspend fun cargarPastelesConOrigen(): Result<RecursoCargado<List<PastelCatalogo>>> {
        val remoto = remoteDataSource.obtenerPasteles()
            .mapCatching { respuesta -> respuesta.data.map { it.toPastelCatalogo() } }

        return remoto.fold(
            onSuccess = { pasteles ->
                guardarSeguro { localDataSource.guardarPasteles(pasteles) }
                Result.success(RecursoCargado(pasteles, desdeCache = false))
            },
            onFailure = { error ->
                if (error is DomainError.SinConexion) {
                    val locales = localDataSource.obtenerPasteles()
                    if (locales.isNotEmpty()) {
                        return Result.success(RecursoCargado(locales, desdeCache = true))
                    }
                }
                Result.failure(error)
            }
        )
    }

    private suspend fun cargarRellenosConOrigen(): Result<RecursoCargado<List<Relleno>>> {
        val remoto = remoteDataSource.obtenerRellenos()
            .mapCatching { respuesta -> respuesta.data.map { it.toRelleno() } }

        return remoto.fold(
            onSuccess = { rellenos ->
                guardarSeguro { localDataSource.guardarRellenos(rellenos) }
                Result.success(RecursoCargado(rellenos, desdeCache = false))
            },
            onFailure = { error ->
                if (error is DomainError.SinConexion) {
                    val locales = localDataSource.obtenerRellenos()
                    if (locales.isNotEmpty()) {
                        return Result.success(RecursoCargado(locales, desdeCache = true))
                    }
                }
                Result.failure(error)
            }
        )
    }

    private suspend fun cargarConfiguracionConOrigen(): Result<RecursoCargado<ConfiguracionTamanos>> {
        val remoto = remoteDataSource.obtenerConfiguracionTamanos()
            .mapCatching { it.toConfiguracionTamanos() }

        return remoto.fold(
            onSuccess = { config ->
                guardarSeguro { localDataSource.guardarConfiguracionTamanos(config) }
                Result.success(RecursoCargado(config, desdeCache = false))
            },
            onFailure = { error ->
                if (error is DomainError.SinConexion) {
                    val local = localDataSource.obtenerConfiguracionTamanos()
                    if (local != null) {
                        return Result.success(RecursoCargado(local, desdeCache = true))
                    }
                }
                Result.failure(error)
            }
        )
    }

    private suspend inline fun guardarSeguro(bloque: () -> Unit) {
        try {
            bloque()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Un error al escribir en caché no debe bloquear los datos recién obtenidos de red.
        }
    }

    private data class RecursoCargado<T>(
        val datos: T,
        val desdeCache: Boolean
    )
}
