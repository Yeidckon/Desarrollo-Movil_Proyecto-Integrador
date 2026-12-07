package com.example.unifood.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unifood.data.repository.AuthRepository
import com.example.unifood.data.repository.EstablecimientoRepository
import com.example.unifood.domain.Establecimiento
import com.example.unifood.domain.Filtros
import com.example.unifood.domain.Producto
import com.example.unifood.domain.Resultado
import com.example.unifood.domain.filtrar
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

data class HomeUiState(
    val cargando: Boolean = true,
    val nombreUsuario: String = "",
    val filtros: Filtros = Filtros(),
    val establecimientos: List<Establecimiento> = emptyList(),
    val totalRegistrados: Int = 0,
    val populares: List<Producto> = emptyList()
)

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(
    private val establecimientoRepository: EstablecimientoRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val filtros = MutableStateFlow(Filtros())
    private val _mensajes = Channel<String>(Channel.BUFFERED)
    val mensajes: Flow<String> = _mensajes.receiveAsFlow()

    private val usuario = authRepository.usuarioActual.filterNotNull()

    val uiState: StateFlow<HomeUiState> = combine(
        usuario,
        usuario.flatMapLatest { establecimientoRepository.observarEstablecimientos(it.id) },
        establecimientoRepository.observarPopulares(),
        filtros
    ) { u, todos, populares, f ->
        HomeUiState(
            cargando = false,
            nombreUsuario = u.nombre.substringBefore(" "),
            filtros = f,
            establecimientos = todos.filtrar(f),
            totalRegistrados = todos.size,
            populares = populares
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    fun onBusqueda(texto: String) = filtros.update { it.copy(texto = texto) }
    fun onToggleAbiertas() = filtros.update { it.copy(abiertas = !it.abiertas) }
    fun onToggleCerradas() = filtros.update { it.copy(cerradas = !it.cerradas) }
    fun onToggleFavoritos() = filtros.update { it.copy(soloFavoritos = !it.soloFavoritos) }
    fun onToggleCategoria(c: String) = filtros.update {
        it.copy(categorias = if (c in it.categorias) it.categorias - c else it.categorias + c)
    }
    fun onRangoPrecio(min: Int, max: Int) = filtros.update { it.copy(precioMin = min, precioMax = max) }
    fun limpiarFiltros() = filtros.update { Filtros() }

    fun alternarFavorito(establecimientoId: Long) {
        viewModelScope.launch {
            val u = usuario.first()
            when (val r = establecimientoRepository.alternarFavorito(u.id, establecimientoId)) {
                is Resultado.Exito -> _mensajes.send(if (r.dato) "Agregado a favoritos" else "Quitado de favoritos")
                is Resultado.Error -> _mensajes.send(r.mensaje)
            }
        }
    }
}
