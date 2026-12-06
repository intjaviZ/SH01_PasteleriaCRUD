package com.javiviz.sh01_pasteleriacrud.features.reportes.domain.usecase

import com.javiviz.sh01_pasteleriacrud.features.reportes.domain.model.AgrupacionVentas
import com.javiviz.sh01_pasteleriacrud.features.reportes.domain.model.ReporteVentas
import com.javiviz.sh01_pasteleriacrud.features.reportes.domain.repository.ReportesRepository
import java.time.LocalDate
import javax.inject.Inject

class ObtenerReporteVentasUseCase @Inject constructor(
    private val repository: ReportesRepository
) {
    suspend operator fun invoke(
        fechaInicio: LocalDate,
        fechaFin: LocalDate,
        agruparPor: AgrupacionVentas
    ): Result<ReporteVentas> = repository.obtenerVentas(fechaInicio, fechaFin, agruparPor)
}
