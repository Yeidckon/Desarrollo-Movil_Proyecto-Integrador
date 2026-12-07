package com.example.unifood.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.unifood.domain.Establecimiento
import com.example.unifood.ui.home.AccionesHome
import com.example.unifood.ui.home.HomeContent
import com.example.unifood.ui.home.HomeUiState
import com.example.unifood.ui.theme.UnifoodTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Pruebas de UI de la pantalla de inicio (lista, contador en vivo, filtros y estado vacío). */
@RunWith(AndroidJUnit4::class)
class HomeScreenTest {
    @get:Rule val compose = createComposeRule()

    private fun est(id: Long, nombre: String, abierta: Boolean = true) = Establecimiento(
        id = id, nombre = nombre, descripcion = "Desc", direccion = "Campus FIM",
        latitud = 25.81, longitud = -108.98, categorias = listOf("Desayuno"),
        precioMin = 20, precioMax = 80, horaApertura = 420, horaCierre = 1200,
        colorArgb = 0xFF0B6E79, calificacion = 4.5, resenas = 10, abierta = abierta
    )

    private val lista = listOf(est(1, "Cafetería de Ingeniería"), est(2, "Cafetería Central", abierta = false))

    @Test fun muestraEstablecimientosYContador() {
        compose.setContent {
            UnifoodTheme { HomeContent(HomeUiState(cargando = false, nombreUsuario = "Ana", establecimientos = lista, totalRegistrados = 2), AccionesHome()) }
        }
        compose.onNodeWithText("Cafetería de Ingeniería").assertIsDisplayed()
        compose.onNodeWithTag("contador").assertIsDisplayed()
        compose.onNodeWithText("2 de 2 establecimientos · en vivo").assertExists()
    }

    @Test fun accionesDeBusquedaYFiltroLleganAlViewModel() {
        var busqueda = ""
        var cerradas = 0
        var abierto = -1L
        compose.setContent {
            UnifoodTheme {
                HomeContent(
                    HomeUiState(cargando = false, establecimientos = lista, totalRegistrados = 2),
                    AccionesHome(onBusqueda = { busqueda = it }, onToggleCerradas = { cerradas++ }, onAbrir = { abierto = it })
                )
            }
        }
        compose.onNodeWithTag("campo_busqueda").performTextInput("central")
        compose.onNodeWithTag("chip_Cerrada").performClick()
        compose.onNodeWithText("Cafetería de Ingeniería").performClick()
        assertEquals("central", busqueda)
        assertEquals(1, cerradas)
        assertEquals(1L, abierto)
    }

    @Test fun sinResultadosMuestraEstadoVacio() {
        compose.setContent {
            UnifoodTheme { HomeContent(HomeUiState(cargando = false, establecimientos = emptyList(), totalRegistrados = 4), AccionesHome()) }
        }
        compose.onNodeWithText("No hay cafeterías con esos filtros").assertIsDisplayed()
    }
}
