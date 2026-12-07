package com.example.unifood.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.unifood.ui.auth.AuthUiState
import com.example.unifood.ui.auth.LoginContent
import com.example.unifood.ui.auth.ModoAuth
import com.example.unifood.ui.theme.UnifoodTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Pruebas de UI del inicio de sesión sobre el composable sin estado. */
@RunWith(AndroidJUnit4::class)
class LoginScreenTest {
    @get:Rule val compose = createComposeRule()

    private fun mostrar(
        inicial: AuthUiState = AuthUiState(),
        onEnviar: () -> Unit = {},
        onDemo: () -> Unit = {}
    ): () -> AuthUiState {
        var state by mutableStateOf(inicial)
        compose.setContent {
            UnifoodTheme {
                LoginContent(
                    state = state,
                    onModo = { state = state.copy(modo = it) },
                    onNombre = { state = state.copy(nombre = it) },
                    onCorreo = { state = state.copy(correo = it) },
                    onContrasena = { state = state.copy(contrasena = it) },
                    onConfirmacion = { state = state.copy(confirmacion = it) },
                    onEnviar = onEnviar,
                    onDemo = onDemo
                )
            }
        }
        return { state }
    }

    @Test fun muestraCamposDeInicioDeSesion() {
        mostrar()
        compose.onNodeWithTag("campo_correo").assertIsDisplayed()
        compose.onNodeWithTag("campo_contrasena").assertIsDisplayed()
        compose.onNodeWithTag("campo_nombre").assertDoesNotExist()
    }

    @Test fun escribirActualizaElEstadoYEnviar() {
        var enviado = false
        val estado = mostrar(onEnviar = { enviado = true })
        compose.onNodeWithTag("campo_correo").performTextInput("demo@uas.edu.mx")
        compose.onNodeWithTag("campo_contrasena").performTextInput("unifood123")
        compose.onNodeWithTag("boton_enviar").performClick()
        assertEquals("demo@uas.edu.mx", estado().correo)
        assertTrue(enviado)
    }

    @Test fun pestanaCrearCuentaMuestraCamposExtra() {
        mostrar()
        compose.onNodeWithText("Crear cuenta").performClick()
        compose.onNodeWithTag("campo_nombre").assertIsDisplayed()
        compose.onNodeWithTag("campo_confirmacion").assertExists()
    }

    @Test fun muestraErroresDeValidacion() {
        mostrar(AuthUiState(errorCorreo = "Correo no válido", errorGeneral = "Contraseña incorrecta"))
        compose.onNodeWithText("Correo no válido").assertIsDisplayed()
        compose.onNodeWithTag("error_general").assertIsDisplayed()
    }

    @Test fun botonDeCuentaDemo() {
        var demo = false
        mostrar(AuthUiState(modo = ModoAuth.INICIAR_SESION), onDemo = { demo = true })
        compose.onNodeWithText("Usar cuenta de demostración").performClick()
        assertTrue(demo)
    }
}
