package com.javiviz.sh01_pasteleriacrud.core.hardware.location

import com.javiviz.sh01_pasteleriacrud.core.hardware.location.data.datasource.GeocodingDataSource
import com.javiviz.sh01_pasteleriacrud.core.hardware.location.data.datasource.LocationDataSource
import com.javiviz.sh01_pasteleriacrud.core.hardware.location.data.repository.LocationRepositoryImpl
import com.javiviz.sh01_pasteleriacrud.core.hardware.location.domain.model.SugerenciaDireccion
import com.javiviz.sh01_pasteleriacrud.core.hardware.location.domain.model.UbicacionActual
import com.javiviz.sh01_pasteleriacrud.core.hardware.location.domain.usecase.ObtenerUbicacionUseCase
import com.javiviz.sh01_pasteleriacrud.core.model.DomainError
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocationRepositoryImplTest {

    private val fakeGeocoding = object : GeocodingDataSource {
        override suspend fun buscarDirecciones(
            consulta: String,
            latBias: Double?,
            lngBias: Double?
        ): Result<List<SugerenciaDireccion>> = Result.success(emptyList())

        override suspend fun obtenerDireccionDeCoordenadas(
            latitud: Double,
            longitud: Double
        ): Result<String?> = Result.success("Av. Central 123, Centro")
    }

    @Test
    fun sinPermiso_devuelvePermisoUbicacionDenegadoSinConsultarGps() = runTest {
        val fakeDataSource = FakeLocationDataSource(
            permiso = false,
            resultado = Result.success(UbicacionActual(16.7531, -93.1161))
        )
        val useCase = ObtenerUbicacionUseCase(LocationRepositoryImpl(fakeDataSource, fakeGeocoding))

        val resultado = useCase()

        assertTrue(resultado.isFailure)
        assertTrue(resultado.exceptionOrNull() is DomainError.PermisoUbicacionDenegado)
        assertEquals(0, fakeDataSource.llamadas)
    }

    @Test
    fun conPermisoYCoordenadasValidas_devuelveUbicacionActual() = runTest {
        val esperada = UbicacionActual(16.7531, -93.1161)
        val fakeDataSource = FakeLocationDataSource(
            permiso = true,
            resultado = Result.success(esperada)
        )
        val useCase = ObtenerUbicacionUseCase(LocationRepositoryImpl(fakeDataSource, fakeGeocoding))

        val resultado = useCase()

        assertTrue(resultado.isSuccess)
        assertEquals(esperada, resultado.getOrThrow())
        assertEquals(1, fakeDataSource.llamadas)
    }

    @Test
    fun coordenadasFueraDeRango_devuelveUbicacionNoDisponible() = runTest {
        val fakeDataSource = FakeLocationDataSource(
            permiso = true,
            resultado = Result.success(UbicacionActual(latitud = 95.0, longitud = -200.0))
        )
        val useCase = ObtenerUbicacionUseCase(LocationRepositoryImpl(fakeDataSource, fakeGeocoding))

        val resultado = useCase()

        assertTrue(resultado.isFailure)
        assertTrue(resultado.exceptionOrNull() is DomainError.UbicacionNoDisponible)
    }

    private class FakeLocationDataSource(
        private val permiso: Boolean,
        private val resultado: Result<UbicacionActual>
    ) : LocationDataSource {
        var llamadas: Int = 0

        override fun tienePermisoUbicacion(): Boolean = permiso

        override suspend fun obtenerUbicacionActual(): Result<UbicacionActual> {
            llamadas++
            return resultado
        }
    }
}
