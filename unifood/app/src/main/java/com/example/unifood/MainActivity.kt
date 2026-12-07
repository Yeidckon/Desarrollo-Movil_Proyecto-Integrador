package com.example.unifood

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.unifood.ui.AppViewModelProvider
import com.example.unifood.ui.auth.EstadoSesion
import com.example.unifood.ui.auth.LoginScreen
import com.example.unifood.ui.auth.SesionViewModel
import com.example.unifood.ui.navigation.UnifoodNavHost
import com.example.unifood.ui.theme.TealOscuro
import com.example.unifood.ui.theme.UnifoodTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Encabezados oscuros: íconos claros en la barra de estado para mantener el contraste
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT))
        setContent {
            UnifoodTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    RaizUnifood()
                }
            }
        }
    }
}

/** Puerta de autenticación: la sesión guardada en DataStore decide la primera pantalla. */
@Composable
fun RaizUnifood(sesionViewModel: SesionViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val estado by sesionViewModel.estado.collectAsStateWithLifecycle()
    when (estado) {
        EstadoSesion.Cargando -> Box(Modifier.fillMaxSize().background(TealOscuro), Alignment.Center) {
            CircularProgressIndicator(color = Color.White)
        }
        EstadoSesion.NoAutenticado -> LoginScreen()
        is EstadoSesion.Autenticado -> UnifoodNavHost()
    }
}
