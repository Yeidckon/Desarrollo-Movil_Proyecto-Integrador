package com.example.unifood.ui.perfil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unifood.data.prefs.PreferenciasRepository
import com.example.unifood.data.repository.AuthRepository
import com.example.unifood.data.repository.EstablecimientoRepository
import com.example.unifood.data.repository.PedidoRepository
import com.example.unifood.domain.Usuario
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PerfilUiState(
    val usuario: Usuario? = null,
    val notificaciones: Boolean = true,
    val pedidos: Int = 0,
    val favoritos: Int = 0,
    val calificaciones: Int = 0
)

@OptIn(ExperimentalCoroutinesApi::class)
class PerfilViewModel(
    private val authRepository: AuthRepository,
    private val preferencias: PreferenciasRepository,
    pedidoRepository: PedidoRepository,
    establecimientoRepository: EstablecimientoRepository
) : ViewModel() {

    private val usuario = authRepository.usuarioActual.filterNotNull()

    val uiState: StateFlow<PerfilUiState> = combine(
        usuario,
        preferencias.notificaciones,
        usuario.flatMapLatest { pedidoRepository.observarPedidos(it.id) },
        usuario.flatMapLatest { establecimientoRepository.observarEstablecimientos(it.id) },
        usuario.flatMapLatest { establecimientoRepository.observarCantidadCalificaciones(it.id) }
    ) { u, notif, pedidos, establecimientos, calificaciones ->
        PerfilUiState(u, notif, pedidos.size, establecimientos.count { it.esFavorito }, calificaciones)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PerfilUiState())

    fun setNotificaciones(activas: Boolean) = viewModelScope.launch { preferencias.setNotificaciones(activas) }

    fun cerrarSesion() = viewModelScope.launch { authRepository.cerrarSesion() }
}
