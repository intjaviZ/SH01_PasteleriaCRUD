package com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.usecase

import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.NuevoPedido
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.Pedido
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.repository.PedidosRepository
import javax.inject.Inject

class CrearPedidoUseCase @Inject constructor(
    private val repository: PedidosRepository
) {
    suspend operator fun invoke(pedido: NuevoPedido): Result<Pedido> =
        repository.crear(pedido)
}
