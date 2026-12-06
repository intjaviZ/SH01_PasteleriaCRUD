package com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.usecase

import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.Pedido
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.repository.PedidosRepository
import javax.inject.Inject

class ObtenerPedidoDetalleUseCase @Inject constructor(
    private val repository: PedidosRepository
) {
    suspend operator fun invoke(id: Int): Result<Pedido> =
        repository.obtenerPorId(id)
}
