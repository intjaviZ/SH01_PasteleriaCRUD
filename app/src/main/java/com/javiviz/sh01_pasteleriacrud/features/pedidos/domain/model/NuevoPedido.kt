package com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model

import java.time.Instant

/** Lo que el cliente captura para crear un pedido v1.3 (multi-pastelería, domicilio, publicación o referencia). */
data class NuevoPedido(
    val pasteleriaId: Int,
    val fechaEntregaEsperada: Instant,
    val tipoEntrega: TipoEntrega = TipoEntrega.RECOGER_EN_LOCAL,
    val direccionEntrega: DireccionEntrega? = null,
    val notasEntrega: String?,
    val items: List<NuevoItemPedido>
)

data class NuevoItemPedido(
    val pastelId: Int,
    val rellenoId: Int?,
    val porcionesTotales: Int,
    val colorPrimario: String? = null,
    val colorSecundario: String? = null,
    val dedicatoria: String? = null,
    val publicacionId: Int? = null,
    val imagenReferenciaId: Int? = null,
    val distribucion: List<DistribucionTorta>? = null
)
