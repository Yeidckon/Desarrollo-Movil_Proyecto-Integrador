package com.example.unifood.ui.pedidos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unifood.data.repository.AuthRepository
import com.example.unifood.data.repository.PedidoRepository
import com.example.unifood.domain.EstadoPedido
import com.example.unifood.domain.Pedido
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class PedidosUiState(
    val cargando: Boolean = true,
    val activos: List<Pedido> = emptyList(),
    val historial: List<Pedido> = emptyList()
)

@OptIn(ExperimentalCoroutinesApi::class)
class PedidosViewModel(
    pedidoRepository: PedidoRepository,
    authRepository: AuthRepository
) : ViewModel() {

    /** Room emite de nuevo cada vez que el Worker cambia un estado: la lista se actualiza sola. */
    val uiState: StateFlow<PedidosUiState> = authRepository.usuarioActual
        .filterNotNull()
        .flatMapLatest { pedidoRepository.observarPedidos(it.id) }
        .map { lista ->
            PedidosUiState(
                cargando = false,
                activos = lista.filter { it.estado != EstadoPedido.LISTO },
                historial = lista.filter { it.estado == EstadoPedido.LISTO }
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PedidosUiState())
}
