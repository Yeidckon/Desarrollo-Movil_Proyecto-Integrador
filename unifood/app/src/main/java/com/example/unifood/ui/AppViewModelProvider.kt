package com.example.unifood.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.unifood.UnifoodApp
import com.example.unifood.ui.auth.AuthViewModel
import com.example.unifood.ui.auth.SesionViewModel
import com.example.unifood.ui.detalle.DetalleViewModel
import com.example.unifood.ui.favoritos.FavoritosViewModel
import com.example.unifood.ui.home.HomeViewModel
import com.example.unifood.ui.mapa.MapaViewModel
import com.example.unifood.ui.pedidos.PedidosViewModel
import com.example.unifood.ui.perfil.PerfilViewModel

/** Fábrica única: cada ViewModel recibe sus dependencias desde el AppContainer. */
object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer { SesionViewModel(app().container.authRepository) }
        initializer { AuthViewModel(app().container.authRepository) }
        initializer {
            HomeViewModel(app().container.establecimientoRepository, app().container.authRepository)
        }
        initializer {
            DetalleViewModel(
                createSavedStateHandle(),
                app().container.establecimientoRepository,
                app().container.pedidoRepository,
                app().container.authRepository,
                app().container.pedidoScheduler
            )
        }
        initializer {
            MapaViewModel(app().container.establecimientoRepository, app().container.authRepository)
        }
        initializer {
            FavoritosViewModel(app().container.establecimientoRepository, app().container.authRepository)
        }
        initializer { PedidosViewModel(app().container.pedidoRepository, app().container.authRepository) }
        initializer {
            PerfilViewModel(
                app().container.authRepository,
                app().container.preferenciasRepository,
                app().container.pedidoRepository,
                app().container.establecimientoRepository
            )
        }
    }
}

private fun CreationExtras.app(): UnifoodApp = this[APPLICATION_KEY] as UnifoodApp
