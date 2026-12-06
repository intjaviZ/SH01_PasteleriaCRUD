package com.javiviz.sh01_pasteleriacrud.features.pedidos.data.repository

import com.javiviz.sh01_pasteleriacrud.features.pedidos.data.datasource.PedidosRemoteDataSource
import com.javiviz.sh01_pasteleriacrud.features.pedidos.data.dto.AceptarCotizacionRequestDto
import com.javiviz.sh01_pasteleriacrud.features.pedidos.data.dto.CancelarRequestDto
import com.javiviz.sh01_pasteleriacrud.features.pedidos.data.dto.CotizarRequestDto
import com.javiviz.sh01_pasteleriacrud.features.pedidos.data.dto.PagarRequestDto
import com.javiviz.sh01_pasteleriacrud.features.pedidos.data.mapper.toCambioEstadoPedido
import com.javiviz.sh01_pasteleriacrud.features.pedidos.data.mapper.toPaginaPedidos
import com.javiviz.sh01_pasteleriacrud.features.pedidos.data.mapper.toPedido
import com.javiviz.sh01_pasteleriacrud.features.pedidos.data.mapper.toRequestDto
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.CambioEstadoPedido
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.FiltroPedidos
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.NuevoPedido
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.PaginaPedidos
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.Pedido
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.repository.PedidosRepository
import java.math.BigDecimal
import javax.inject.Inject

class PedidosRepositoryImpl @Inject constructor(
    private val remoteDataSource: PedidosRemoteDataSource
) : PedidosRepository {

    override suspend fun listar(filtro: FiltroPedidos): Result<PaginaPedidos> =
        remoteDataSource.listar(filtro).mapCatching { it.toPaginaPedidos() }

    override suspend fun crear(pedido: NuevoPedido): Result<Pedido> =
        remoteDataSource.crear(pedido.toRequestDto()).mapCatching { it.toPedido() }

    override suspend fun obtenerPorId(id: Int): Result<Pedido> =
        remoteDataSource.obtenerPorId(id).mapCatching { it.toPedido() }

    override suspend fun cotizar(
        id: Int,
        precioFinal: BigDecimal,
        notasCotizacion: String?
    ): Result<CambioEstadoPedido> =
        remoteDataSource.cotizar(
            id = id,
            request = CotizarRequestDto(
                precioFinal = precioFinal.toDouble(),
                notasCotizacion = notasCotizacion?.trim()?.ifEmpty { null }
            )
        ).mapCatching { it.toCambioEstadoPedido() }

    override suspend fun aceptarCotizacion(
        id: Int,
        totalAceptado: BigDecimal
    ): Result<CambioEstadoPedido> =
        remoteDataSource.aceptarCotizacion(
            id = id,
            request = AceptarCotizacionRequestDto(totalAceptado = totalAceptado.toDouble())
        ).mapCatching { it.toCambioEstadoPedido() }

    override suspend fun pagar(id: Int, montoRecibido: BigDecimal?): Result<CambioEstadoPedido> =
        remoteDataSource.pagar(id, PagarRequestDto(montoRecibido?.toDouble()))
            .mapCatching { it.toCambioEstadoPedido() }

    override suspend fun entregar(id: Int): Result<CambioEstadoPedido> =
        remoteDataSource.entregar(id).mapCatching { it.toCambioEstadoPedido() }

    override suspend fun cancelar(id: Int, motivo: String?): Result<CambioEstadoPedido> =
        remoteDataSource.cancelar(id, CancelarRequestDto(motivo?.trim()?.ifEmpty { null }))
            .mapCatching { it.toCambioEstadoPedido() }
}
