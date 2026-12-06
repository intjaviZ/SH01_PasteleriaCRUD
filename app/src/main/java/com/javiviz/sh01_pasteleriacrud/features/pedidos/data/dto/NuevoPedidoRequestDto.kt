package com.javiviz.sh01_pasteleriacrud.features.pedidos.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Los null no se envían (`explicitNulls = false` en el Json de NetworkModule). */
@Serializable
data class NuevoPedidoRequestDto(
    @SerialName("pasteleria_id") val pasteleriaId: Int,
    @SerialName("fecha_entrega_esperada") val fechaEntregaEsperada: String,
    @SerialName("tipo_entrega") val tipoEntrega: String,
    @SerialName("direccion_entrega") val direccionEntrega: DireccionEntregaDto? = null,
    @SerialName("notas_entrega") val notasEntrega: String? = null,
    val items: List<NuevoItemRequestDto>
)

@Serializable
data class NuevoItemRequestDto(
    @SerialName("pastel_catalogo_id") val pastelCatalogoId: Int,
    @SerialName("relleno_id") val rellenoId: Int? = null,
    @SerialName("porciones_totales") val porcionesTotales: Int,
    @SerialName("color_primario") val colorPrimario: String? = null,
    @SerialName("color_secundario") val colorSecundario: String? = null,
    val dedicatoria: String? = null,
    @SerialName("publicacion_id") val publicacionId: Int? = null,
    @SerialName("imagen_referencia_id") val imagenReferenciaId: Int? = null,
    val distribucion: List<DistribucionDto>? = null
)
