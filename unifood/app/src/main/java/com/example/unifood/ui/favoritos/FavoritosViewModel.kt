package com.example.unifood.ui.favoritos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unifood.data.repository.AuthRepository
import com.example.unifood.data.repository.EstablecimientoRepository
import com.example.unifood.domain.Establecimiento
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FavoritosUiState(
    val cargando: Boolean = true,
    val favoritos: List<Establecimiento> = emptyList()
)

@OptIn(ExperimentalCoroutinesApi::class)
class FavoritosViewModel(
    private val establecimientoRepository: EstablecimientoRepository,
    authRepository: AuthRepository
) : ViewModel() {

    private val usuario = authRepository.usuarioActual.filterNotNull()

    val uiState: StateFlow<FavoritosUiState> = usuario
        .flatMapLatest { establecimientoRepository.observarEstablecimientos(it.id) }
        .map { lista -> FavoritosUiState(false, lista.filter { it.esFavorito }) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FavoritosUiState())

    fun quitar(establecimientoId: Long) = viewModelScope.launch {
        establecimientoRepository.alternarFavorito(usuario.first().id, establecimientoId)
    }
}
