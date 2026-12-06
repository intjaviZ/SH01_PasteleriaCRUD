package com.javiviz.sh01_pasteleriacrud.features.reportes.domain.repository

import com.javiviz.sh01_pasteleriacrud.features.reportes.domain.model.AgrupacionVentas
import com.javiviz.sh01_pasteleriacrud.features.reportes.domain.model.ReporteVentas
import java.time.LocalDate

interface ReportesRepository {
    suspend fun obtenerVentas(
        fechaInicio: LocalDate,
        fechaFin: LocalDate,
        agruparPor: AgrupacionVentas
    ): Result<ReporteVentas>
}
