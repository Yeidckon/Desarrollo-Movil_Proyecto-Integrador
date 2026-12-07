package com.example.unifood.ui.detalle

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unifood.data.repository.AuthRepository
import com.example.unifood.data.repository.EstablecimientoRepository
import com.example.unifood.data.repository.NuevoPedido
import com.example.unifood.data.repository.PedidoRepository
import com.example.unifood.data.repository.PedidoScheduler
import com.example.unifood.domain.Carrito
import com.example.unifood.domain.Establecimiento
import com.example.unifood.domain.Producto
import com.example.unifood.domain.Resena
import com.example.unifood.domain.Resultado
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DetalleUiState(
    val cargando: Boolean = true,
    val establecimiento: Establecimiento? = null,
    val menu: List<Producto> = emptyList(),
    val resenas: List<Resena> = emptyList(),
    val carrito: Carrito = Carrito(),
    val enviando: Boolean = false
) {
    val total: Int get() = carrito.total(menu)
}

sealed interface EventoDetalle {
    data class Mensaje(val texto: String) : EventoDetalle
    data class PedidoCreado(val id: Long) : EventoDetalle
}

@OptIn(ExperimentalCoroutinesApi::class)
class DetalleViewModel(
    savedStateHandle: SavedStateHandle,
    private val establecimientoRepository: EstablecimientoRepository,
    private val pedidoRepository: PedidoRepository,
    private val authRepository: AuthRepository,
    private val scheduler: PedidoScheduler
) : ViewModel() {

    private val establecimientoId: Long = checkNotNull(savedStateHandle.get<Long>(ARG_ID)) {
        "Falta el argumento $ARG_ID"
    }

    private val carrito = MutableStateFlow(Carrito())
    private val enviando = MutableStateFlow(false)
    private val _eventos = Channel<EventoDetalle>(Channel.BUFFERED)
    val eventos: Flow<EventoDetalle> = _eventos.receiveAsFlow()

    private val usuario = authRepository.usuarioActual.filterNotNull()

    val uiState: StateFlow<DetalleUiState> = combine(
        usuario.flatMapLatest { establecimientoRepository.observarEstablecimiento(establecimientoId, it.id) },
        establecimientoRepository.observarMenu(establecimientoId),
        establecimientoRepository.observarResenas(establecimientoId),
        carrito,
        enviando
    ) { est, menu, resenas, c, env ->
        DetalleUiState(false, est, menu, resenas, c, env)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DetalleUiState())

    fun agregar(productoId: Long) = carrito.update { it.agregar(productoId) }
    fun quitar(productoId: Long) = carrito.update { it.quitar(productoId) }

    fun alternarFavorito() = viewModelScope.launch {
        val u = usuario.first()
        when (val r = establecimientoRepository.alternarFavorito(u.id, establecimientoId)) {
            is Resultado.Exito -> _eventos.send(EventoDetalle.Mensaje(if (r.dato) "Agregado a favoritos" else "Quitado de favoritos"))
            is Resultado.Error -> _eventos.send(EventoDetalle.Mensaje(r.mensaje))
        }
    }

    fun calificar(estrellas: Int, comentario: String) = viewModelScope.launch {
        val u = usuario.first()
        when (val r = establecimientoRepository.calificar(u, establecimientoId, estrellas, comentario)) {
            is Resultado.Exito -> _eventos.send(EventoDetalle.Mensaje("¡Gracias! Tu calificación se guardó"))
            is Resultado.Error -> _eventos.send(EventoDetalle.Mensaje(r.mensaje))
        }
    }

    fun confirmarPedido(entrega: String, hora: String, fecha: String?, metodoPago: String) {
        val estado = uiState.value
        val est = estado.establecimiento ?: return
        if (enviando.value) return
        if (estado.carrito.totalPiezas == 0) {
            viewModelScope.launch { _eventos.send(EventoDetalle.Mensaje("Agrega al menos un producto")) }
            return
        }
        if (!est.abierta && fecha == null) {
            viewModelScope.launch {
                _eventos.send(EventoDetalle.Mensaje("${est.nombre} está cerrada: programa el pedido para otro día"))
            }
            return
        }
        enviando.value = true
        viewModelScope.launch {
            val u = usuario.first()
            val r = pedidoRepository.crear(
                NuevoPedido(
                    usuarioId = u.id,
                    establecimientoId = est.id,
                    establecimientoNombre = est.nombre,
                    detalle = estado.carrito.detalle(estado.menu),
                    total = estado.total,
                    entrega = entrega,
                    hora = hora,
                    fecha = fecha,
                    metodoPago = metodoPago
                )
            )
            enviando.value = false
            when (r) {
                is Resultado.Exito -> {
                    carrito.value = Carrito()
                    scheduler.programarSeguimiento(r.dato)
                    _eventos.send(EventoDetalle.PedidoCreado(r.dato))
                }
                is Resultado.Error -> _eventos.send(EventoDetalle.Mensaje(r.mensaje))
            }
        }
    }

    companion object {
        const val ARG_ID = "establecimientoId"
    }
}
