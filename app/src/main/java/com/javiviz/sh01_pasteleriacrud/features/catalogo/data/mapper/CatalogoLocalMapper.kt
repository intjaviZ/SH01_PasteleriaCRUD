package com.javiviz.sh01_pasteleriacrud.features.catalogo.data.mapper

import com.javiviz.sh01_pasteleriacrud.features.catalogo.data.local.entity.ConfiguracionTamanosEntity
import com.javiviz.sh01_pasteleriacrud.features.catalogo.data.local.entity.PastelEntity
import com.javiviz.sh01_pasteleriacrud.features.catalogo.data.local.entity.RellenoEntity
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.ConfiguracionImagenes
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.ConfiguracionTamanos
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.PastelCatalogo
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.Relleno
import java.math.BigDecimal

fun PastelCatalogo.toEntity(): PastelEntity = PastelEntity(
    id = id,
    nombre = nombre,
    permiteRelleno = permiteRelleno,
    precioBasePorcion = precioBasePorcion.toPlainString(),
    activo = activo
)

fun PastelEntity.toDomain(): PastelCatalogo = PastelCatalogo(
    id = id,
    nombre = nombre,
    permiteRelleno = permiteRelleno,
    precioBasePorcion = BigDecimal(precioBasePorcion),
    activo = activo
)

fun Relleno.toEntity(): RellenoEntity = RellenoEntity(
    id = id,
    nombre = nombre,
    activo = activo
)

fun RellenoEntity.toDomain(): Relleno = Relleno(
    id = id,
    nombre = nombre,
    activo = activo
)

fun ConfiguracionTamanos.toEntity(actualizadoEnEpochMillis: Long = System.currentTimeMillis()): ConfiguracionTamanosEntity =
    ConfiguracionTamanosEntity(
        id = ConfiguracionTamanosEntity.SINGLETON_ID,
        porcionesMinimas = porcionesMinimas,
        porcionesMaximas = porcionesMaximas,
        multiplo = multiplo,
        opcionesPorciones = opcionesPorciones,
        umbralDistribucion = umbralDistribucion,
        dedicatoriaMaxCaracteres = dedicatoriaMaxCaracteres,
        margenMinimoEntregaHoras = margenMinimoEntregaHoras,
        metodosPago = metodosPago,
        tiposEntrega = tiposEntrega,
        formatosImagenPermitidos = imagenes.formatosPermitidos,
        tamanoMaximoImagenBytes = imagenes.tamanoMaximoBytes,
        actualizadoEnEpochMillis = actualizadoEnEpochMillis
    )

fun ConfiguracionTamanosEntity.toDomain(): ConfiguracionTamanos = ConfiguracionTamanos(
    porcionesMinimas = porcionesMinimas,
    porcionesMaximas = porcionesMaximas,
    multiplo = multiplo,
    opcionesPorciones = opcionesPorciones,
    umbralDistribucion = umbralDistribucion,
    dedicatoriaMaxCaracteres = dedicatoriaMaxCaracteres,
    margenMinimoEntregaHoras = margenMinimoEntregaHoras,
    metodosPago = metodosPago,
    tiposEntrega = tiposEntrega,
    imagenes = ConfiguracionImagenes(
        formatosPermitidos = formatosImagenPermitidos,
        tamanoMaximoBytes = tamanoMaximoImagenBytes
    )
)
