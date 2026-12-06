package com.javiviz.sh01_pasteleriacrud.features.publicaciones.data.mapper

import com.javiviz.sh01_pasteleriacrud.core.network.UrlImagenesHelper
import com.javiviz.sh01_pasteleriacrud.core.network.mapper.toInstantOrThrow
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.data.dto.CambioVisibilidadPublicacionDto
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.data.dto.CrearPublicacionRequestDto
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.data.dto.EditarPublicacionRequestDto
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.data.dto.PasteleriaDto
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.data.dto.PasteleriasPaginadasDto
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.data.dto.PublicacionDto
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.data.dto.PublicacionesPaginadasDto
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.CambioVisibilidadPublicacion
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.EditarPublicacion
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.NuevaPublicacion
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.PaginaPastelerias
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.PaginaPublicaciones
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.Pasteleria
import com.javiviz.sh01_pasteleriacrud.features.publicaciones.domain.model.Publicacion
import java.math.BigDecimal

fun PasteleriaDto.toPasteleria(): Pasteleria = Pasteleria(
    id = id,
    nombre = nombre,
    descripcion = descripcion,
    direccion = direccion,
    telefono = telefono,
    activa = activa
)

fun PasteleriasPaginadasDto.toPaginaPastelerias(): PaginaPastelerias {
    val lista = data.map { it.toPasteleria() }
    val pag = paginacion
    return PaginaPastelerias(
        data = lista,
        page = pag?.page ?: 1,
        limit = pag?.limit ?: lista.size.coerceAtLeast(1),
        totalRegistros = pag?.totalRegistros ?: lista.size,
        totalPaginas = pag?.totalPaginas ?: 1
    )
}

fun PublicacionDto.toPublicacion(): Publicacion {
    val precioPorcion = precioBasePorcion.toBigDecimal()
    val total = precioTotal?.toBigDecimal() ?: precioPorcion.multiply(BigDecimal(porciones))
    return Publicacion(
        id = id,
        pasteleriaId = pasteleriaId,
        pasteleriaNombre = pasteleriaNombre,
        titulo = titulo,
        descripcion = descripcion,
        imagenUrl = UrlImagenesHelper.resolverUrl(imagenUrl) ?: imagenUrl,
        saborId = saborId,
        saborNombre = saborNombre,
        porciones = porciones,
        precioBasePorcion = precioPorcion,
        precioTotal = total,
        activa = activa,
        fechaPublicacion = fechaPublicacion.toInstantOrThrow(),
        fechaActualizacion = fechaActualizacion?.toInstantOrThrow()
    )
}

fun PublicacionesPaginadasDto.toPaginaPublicaciones(): PaginaPublicaciones {
    val lista = data.map { it.toPublicacion() }
    val pag = paginacion
    return PaginaPublicaciones(
        data = lista,
        page = pag?.page ?: 1,
        limit = pag?.limit ?: lista.size.coerceAtLeast(1),
        totalRegistros = pag?.totalRegistros ?: lista.size,
        totalPaginas = pag?.totalPaginas ?: 1
    )
}

fun CambioVisibilidadPublicacionDto.toCambioVisibilidad(): CambioVisibilidadPublicacion =
    CambioVisibilidadPublicacion(
        id = id,
        activa = activa,
        fechaActualizacion = fechaActualizacion?.toInstantOrThrow()
    )

fun NuevaPublicacion.toRequestDto(): CrearPublicacionRequestDto = CrearPublicacionRequestDto(
    titulo = titulo.trim(),
    descripcion = descripcion?.trim()?.takeIf { it.isNotEmpty() },
    saborId = saborId,
    porciones = porciones,
    precioBasePorcion = precioBasePorcion.toDouble(),
    imagenId = imagenId
)

fun EditarPublicacion.toRequestDto(): EditarPublicacionRequestDto = EditarPublicacionRequestDto(
    titulo = titulo?.trim(),
    descripcion = descripcion?.trim(),
    saborId = saborId,
    porciones = porciones,
    precioBasePorcion = precioBasePorcion?.toDouble(),
    imagenId = imagenId
)
