package com.example.unifood.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unifood.data.local.DatosIniciales
import com.example.unifood.data.repository.AuthRepository
import com.example.unifood.domain.Resultado
import com.example.unifood.domain.Usuario
import com.example.unifood.domain.Validaciones
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface EstadoSesion {
    data object Cargando : EstadoSesion
    data object NoAutenticado : EstadoSesion
    data class Autenticado(val usuario: Usuario) : EstadoSesion
}

/** Decide qué mostrar al abrir la app: login o contenido principal. */
class SesionViewModel(authRepository: AuthRepository) : ViewModel() {
    val estado: StateFlow<EstadoSesion> = authRepository.usuarioActual
        .map { usuario -> if (usuario == null) EstadoSesion.NoAutenticado else EstadoSesion.Autenticado(usuario) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), EstadoSesion.Cargando)
}

enum class ModoAuth { INICIAR_SESION, REGISTRO }

data class AuthUiState(
    val modo: ModoAuth = ModoAuth.INICIAR_SESION,
    val nombre: String = "",
    val correo: String = "",
    val contrasena: String = "",
    val confirmacion: String = "",
    val errorNombre: String? = null,
    val errorCorreo: String? = null,
    val errorContrasena: String? = null,
    val errorConfirmacion: String? = null,
    val errorGeneral: String? = null,
    val cargando: Boolean = false
)

class AuthViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun cambiarModo(modo: ModoAuth) = _uiState.update { AuthUiState(modo = modo, correo = it.correo) }
    fun onNombre(v: String) = _uiState.update { it.copy(nombre = v, errorNombre = null, errorGeneral = null) }
    fun onCorreo(v: String) = _uiState.update { it.copy(correo = v, errorCorreo = null, errorGeneral = null) }
    fun onContrasena(v: String) = _uiState.update { it.copy(contrasena = v, errorContrasena = null, errorGeneral = null) }
    fun onConfirmacion(v: String) = _uiState.update { it.copy(confirmacion = v, errorConfirmacion = null, errorGeneral = null) }

    fun usarCuentaDemo() = _uiState.update {
        AuthUiState(correo = DatosIniciales.CORREO_DEMO, contrasena = DatosIniciales.CONTRASENA_DEMO)
    }

    fun enviar() {
        val s = _uiState.value
        if (s.cargando) return
        val registro = s.modo == ModoAuth.REGISTRO
        val conErrores = s.copy(
            errorNombre = if (registro) Validaciones.nombre(s.nombre) else null,
            errorCorreo = Validaciones.correo(s.correo),
            errorContrasena = if (registro) Validaciones.contrasena(s.contrasena)
            else if (s.contrasena.isEmpty()) "Ingresa tu contraseña" else null,
            errorConfirmacion = if (registro) Validaciones.confirmacion(s.contrasena, s.confirmacion) else null
        )
        if (listOf(conErrores.errorNombre, conErrores.errorCorreo, conErrores.errorContrasena, conErrores.errorConfirmacion).any { it != null }) {
            _uiState.value = conErrores
            return
        }
        _uiState.update { it.copy(cargando = true, errorGeneral = null) }
        viewModelScope.launch {
            val resultado = if (registro) authRepository.registrar(s.nombre, s.correo, s.contrasena)
            else authRepository.iniciarSesion(s.correo, s.contrasena)
            _uiState.update {
                when (resultado) {
                    is Resultado.Exito -> AuthUiState()
                    is Resultado.Error -> it.copy(cargando = false, errorGeneral = resultado.mensaje)
                }
            }
        }
    }
}
