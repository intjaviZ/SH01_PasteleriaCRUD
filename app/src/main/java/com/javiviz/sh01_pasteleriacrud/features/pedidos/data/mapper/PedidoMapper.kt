package com.javiviz.sh01_pasteleriacrud.features.pedidos.data.mapper

import com.javiviz.sh01_pasteleriacrud.core.model.Rol
import com.javiviz.sh01_pasteleriacrud.core.network.UrlImagenesHelper
import com.javiviz.sh01_pasteleriacrud.core.network.mapper.toEnumOrThrow
import com.javiviz.sh01_pasteleriacrud.core.network.mapper.toInstantOrThrow
import com.javiviz.sh01_pasteleriacrud.features.pedidos.data.dto.CambioEstadoDto
import com.javiviz.sh01_pasteleriacrud.features.pedidos.data.dto.ClienteResumenDto
import com.javiviz.sh01_pasteleriacrud.features.pedidos.data.dto.DireccionEntregaDto
import com.javiviz.sh01_pasteleriacrud.features.pedidos.data.dto.DistribucionDto
import com.javiviz.sh01_pasteleriacrud.features.pedidos.data.dto.ItemPedidoDto
import com.javiviz.sh01_pasteleriacrud.features.pedidos.data.dto.NuevoItemRequestDto
import com.javiviz.sh01_pasteleriacrud.features.pedidos.data.dto.NuevoPedidoRequestDto
import com.javiviz.sh01_pasteleriacrud.features.pedidos.data.dto.PasteleriaResumenDto
import com.javiviz.sh01_pasteleriacrud.features.pedidos.data.dto.PedidoDto
import com.javiviz.sh01_pasteleriacrud.features.pedidos.data.dto.PedidoResumenDto
import com.javiviz.sh01_pasteleriacrud.features.pedidos.data.dto.PedidosPaginadosDto
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.CambioEstadoPedido
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.ClienteResumen
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.DireccionEntrega
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.DistribucionTorta
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.ItemPedido
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.NuevoItemPedido
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.NuevoPedido
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.PaginaPedidos
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.PasteleriaResumen
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.Pedido
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.PedidoResumen
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.TipoEntrega

// ---------- Response -> modelo ----------

fun PedidoDto.toPedido(): Pedido = Pedido(
    id = id,
    clienteId = clienteId,
    cliente = cliente?.toClienteResumen(),
    pasteleria = pasteleria?.toPasteleriaResumen(),
    fechaCreacion = fechaCreacion.toInstantOrThrow(),
    fechaEntregaEsperada = fechaEntregaEsperada.toInstantOrThrow(),
    estado = estado.toEnumOrThrow("estado"),
    totalEstimado = totalEstimado?.toBigDecimal(),
    metodoPago = metodoPago.toEnumOrThrow("metodo_pago"),
    tipoEntrega = tipoEntrega.toEnumOrThrow("tipo_entrega"),
    direccionEntrega = direccionEntrega?.toDireccionEntrega(),
    notasEntrega = notasEntrega,
    notasCotizacion = notasCotizacion,
    motivoCancelacion = motivoCancelacion,
    canceladoPor = canceladoPor?.let { valor -> Rol.entries.firstOrNull { it.name == valor } },
    items = items.map { it.toItemPedido() }
)

private fun ClienteResumenDto.toClienteResumen(): ClienteResumen =
    ClienteResumen(id = id, nombre = nombre, telefono = telefono)

private fun PasteleriaResumenDto.toPasteleriaResumen(): PasteleriaResumen =
    PasteleriaResumen(id = id, nombre = nombre)

private fun DireccionEntregaDto.toDireccionEntrega(): DireccionEntrega = DireccionEntrega(
    direccion = direccion,
    referencias = referencias,
    latitud = latitud,
    longitud = longitud
)

private fun ItemPedidoDto.toItemPedido(): ItemPedido = ItemPedido(
    id = id,
    pastelId = pastelCatalogoId,
    pastelNombre = pastelNombre,
    rellenoId = rellenoId,
    rellenoNombre = rellenoNombre,
    porcionesTotales = porcionesTotales,
    colorPrimario = colorPrimario,
    colorSecundario = colorSecundario,
    dedicatoria = dedicatoria,
    precioUnitario = precioUnitario?.toBigDecimal(),
    publicacionId = publicacionId,
    publicacionTitulo = publicacionTitulo,
    imagenReferenciaId = imagenReferenciaId,
    imagenReferenciaUrl = UrlImagenesHelper.resolverUrl(imagenReferenciaUrl),
    distribucion = distribucion.map { DistribucionTorta(it.porcionesTorta, it.cantidad) }
)

fun PedidoResumenDto.toPedidoResumen(): PedidoResumen = PedidoResumen(
    id = id,
    clienteId = clienteId,
    pasteleria = pasteleria?.toPasteleriaResumen(),
    fechaCreacion = fechaCreacion.toInstantOrThrow(),
    fechaEntregaEsperada = fechaEntregaEsperada.toInstantOrThrow(),
    estado = estado.toEnumOrThrow("estado"),
    totalEstimado = totalEstimado?.toBigDecimal(),
    metodoPago = metodoPago.toEnumOrThrow("metodo_pago"),
    tipoEntrega = tipoEntrega.toEnumOrThrow("tipo_entrega"),
    notasEntrega = notasEntrega,
    totalItems = totalItems
)

fun PedidosPaginadosDto.toPaginaPedidos(): PaginaPedidos = PaginaPedidos(
    data = data.map { it.toPedidoResumen() },
    page = paginacion.page,
    limit = paginacion.limit,
    totalRegistros = paginacion.totalRegistros,
    totalPaginas = paginacion.totalPaginas
)

fun CambioEstadoDto.toCambioEstadoPedido(): CambioEstadoPedido = CambioEstadoPedido(
    id = id,
    estado = estado.toEnumOrThrow("estado"),
    fechaCambio = (fechaCotizacion ?: fechaPago ?: fechaEntregaReal ?: fechaCancelacion)?.toInstantOrThrow(),
    totalEstimado = totalEstimado?.toBigDecimal(),
    notasCotizacion = notasCotizacion,
    montoRecibido = montoRecibido?.toBigDecimal(),
    motivoCancelacion = motivoCancelacion,
    canceladoPor = canceladoPor?.let { valor -> Rol.entries.firstOrNull { it.name == valor } }
)

// ---------- Modelo -> Request ----------

fun NuevoPedido.toRequestDto(): NuevoPedidoRequestDto {
    // Contrato v1.3: nunca enviar direccion_entrega cuando tipo_entrega == RECOGER_EN_LOCAL,
    // y latitud/longitud siempre se envían juntas o ambas omitidas.
    val direccionDto = if (tipoEntrega == TipoEntrega.DOMICILIO) {
        direccionEntrega?.let { dir ->
            val conCoords = dir.latitud != null && dir.longitud != null
            DireccionEntregaDto(
                direccion = dir.direccion.trim(),
                referencias = dir.referencias?.trim()?.ifEmpty { null },
                latitud = if (conCoords) dir.latitud else null,
                longitud = if (conCoords) dir.longitud else null
            )
        }
    } else null

    return NuevoPedidoRequestDto(
        pasteleriaId = pasteleriaId,
        fechaEntregaEsperada = fechaEntregaEsperada.toString(),
        tipoEntrega = tipoEntrega.name,
        direccionEntrega = direccionDto,
        notasEntrega = notasEntrega?.trim()?.ifEmpty { null },
        items = items.map { it.toRequestDto() }
    )
}

private fun NuevoItemPedido.toRequestDto(): NuevoItemRequestDto = NuevoItemRequestDto(
    pastelCatalogoId = pastelId,
    rellenoId = rellenoId,
    porcionesTotales = porcionesTotales,
    colorPrimario = colorPrimario?.trim()?.ifEmpty { null },
    colorSecundario = colorSecundario?.trim()?.ifEmpty { null },
    dedicatoria = dedicatoria?.trim()?.ifEmpty { null },
    publicacionId = publicacionId,
    imagenReferenciaId = imagenReferenciaId,
    distribucion = distribucion?.map { DistribucionDto(it.porcionesTorta, it.cantidad) }
)
