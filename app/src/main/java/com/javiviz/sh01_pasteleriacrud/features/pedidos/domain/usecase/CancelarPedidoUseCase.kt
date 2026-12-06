package com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.usecase

import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.CambioEstadoPedido
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.repository.PedidosRepository
import javax.inject.Inject

class CancelarPedidoUseCase @Inject constructor(
    private val repository: PedidosRepository
) {
    suspend operator fun invoke(id: Int, motivo: String?): Result<CambioEstadoPedido> =
        repository.cancelar(id, motivo)
}
