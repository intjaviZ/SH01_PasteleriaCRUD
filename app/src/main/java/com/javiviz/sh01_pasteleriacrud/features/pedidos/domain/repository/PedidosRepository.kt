package com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.repository

import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.CambioEstadoPedido
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.FiltroPedidos
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.NuevoPedido
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.PaginaPedidos
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.Pedido
import java.math.BigDecimal

interface PedidosRepository {
    suspend fun listar(filtro: FiltroPedidos): Result<PaginaPedidos>
    suspend fun crear(pedido: NuevoPedido): Result<Pedido>
    suspend fun obtenerPorId(id: Int): Result<Pedido>
    suspend fun cotizar(id: Int, precioFinal: BigDecimal, notasCotizacion: String?): Result<CambioEstadoPedido>
    suspend fun aceptarCotizacion(id: Int, totalAceptado: BigDecimal): Result<CambioEstadoPedido>
    suspend fun pagar(id: Int, montoRecibido: BigDecimal?): Result<CambioEstadoPedido>
    suspend fun entregar(id: Int): Result<CambioEstadoPedido>
    suspend fun cancelar(id: Int, motivo: String?): Result<CambioEstadoPedido>
}
