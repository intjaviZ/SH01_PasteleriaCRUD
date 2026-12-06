package com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.usecase

import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.CambioEstadoPedido
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.repository.PedidosRepository
import java.math.BigDecimal
import javax.inject.Inject

class CotizarPedidoUseCase @Inject constructor(
    private val repository: PedidosRepository
) {
    suspend operator fun invoke(
        id: Int,
        precioFinal: BigDecimal,
        notasCotizacion: String? = null
    ): Result<CambioEstadoPedido> = repository.cotizar(id, precioFinal, notasCotizacion)
}
