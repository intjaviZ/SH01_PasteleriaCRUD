package com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.usecase

import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.FiltroPedidos
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.PaginaPedidos
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.repository.PedidosRepository
import javax.inject.Inject

class ListarPedidosUseCase @Inject constructor(
    private val repository: PedidosRepository
) {
    suspend operator fun invoke(filtro: FiltroPedidos): Result<PaginaPedidos> =
        repository.listar(filtro)
}
