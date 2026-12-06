package com.javiviz.sh01_pasteleriacrud.features.pedidos.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PedidoDto(
    val id: Int,
    @SerialName("cliente_id") val clienteId: Int,
    val cliente: ClienteResumenDto? = null,
    val pasteleria: PasteleriaResumenDto? = null,
    @SerialName("fecha_creacion") val fechaCreacion: String,
    @SerialName("fecha_entrega_esperada") val fechaEntregaEsperada: String,
    val estado: String,
    @SerialName("total_estimado") val totalEstimado: Double? = null,
    @SerialName("metodo_pago") val metodoPago: String,
    @SerialName("tipo_entrega") val tipoEntrega: String = "RECOGER_EN_LOCAL",
    @SerialName("direccion_entrega") val direccionEntrega: DireccionEntregaDto? = null,
    @SerialName("notas_entrega") val notasEntrega: String? = null,
    @SerialName("notas_cotizacion") val notasCotizacion: String? = null,
    @SerialName("motivo_cancelacion") val motivoCancelacion: String? = null,
    @SerialName("cancelado_por") val canceladoPor: String? = null,
    val items: List<ItemPedidoDto> = emptyList()
)

@Serializable
data class ClienteResumenDto(
    val id: Int,
    val nombre: String,
    val telefono: String? = null
)

@Serializable
data class ItemPedidoDto(
    val id: Int,
    @SerialName("pastel_catalogo_id") val pastelCatalogoId: Int,
    @SerialName("pastel_nombre") val pastelNombre: String? = null,
    @SerialName("relleno_id") val rellenoId: Int? = null,
    @SerialName("relleno_nombre") val rellenoNombre: String? = null,
    @SerialName("porciones_totales") val porcionesTotales: Int,
    @SerialName("color_primario") val colorPrimario: String? = null,
    @SerialName("color_secundario") val colorSecundario: String? = null,
    val dedicatoria: String? = null,
    @SerialName("precio_unitario") val precioUnitario: Double? = null,
    @SerialName("publicacion_id") val publicacionId: Int? = null,
    @SerialName("publicacion_titulo") val publicacionTitulo: String? = null,
    @SerialName("imagen_referencia_id") val imagenReferenciaId: Int? = null,
    @SerialName("imagen_referencia_url") val imagenReferenciaUrl: String? = null,
    val distribucion: List<DistribucionDto> = emptyList()
)
