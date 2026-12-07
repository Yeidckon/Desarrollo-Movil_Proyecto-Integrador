package com.example.unifood.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.unifood.ui.detalle.DetalleScreen
import com.example.unifood.ui.detalle.DetalleViewModel
import com.example.unifood.ui.favoritos.FavoritosScreen
import com.example.unifood.ui.home.HomeScreen
import com.example.unifood.ui.mapa.MapaScreen
import com.example.unifood.ui.pedidos.PedidosScreen
import com.example.unifood.ui.perfil.PerfilScreen
import com.example.unifood.ui.theme.TealClaro
import com.example.unifood.ui.theme.TealOscuro
import com.example.unifood.ui.theme.TextoSecundario

object Rutas {
    const val INICIO = "inicio"
    const val MAPA = "mapa?foco={foco}"
    const val PEDIDOS = "pedidos"
    const val FAVORITOS = "favoritos"
    const val PERFIL = "perfil"
    const val DETALLE = "detalle/{${DetalleViewModel.ARG_ID}}"

    fun mapa(foco: Long? = null) = "mapa?foco=${foco ?: -1}"
    fun detalle(id: Long) = "detalle/$id"
}

private data class Pestana(val ruta: String, val destino: String, val etiqueta: String, val icono: ImageVector, val iconoSel: ImageVector)

private val PESTANAS = listOf(
    Pestana(Rutas.INICIO, Rutas.INICIO, "Inicio", Icons.Outlined.Home, Icons.Filled.Home),
    Pestana(Rutas.MAPA, Rutas.mapa(), "Mapa", Icons.Outlined.Map, Icons.Filled.Map),
    Pestana(Rutas.PEDIDOS, Rutas.PEDIDOS, "Pedidos", Icons.Outlined.Receipt, Icons.Filled.Receipt),
    Pestana(Rutas.FAVORITOS, Rutas.FAVORITOS, "Favoritos", Icons.Outlined.FavoriteBorder, Icons.Filled.Favorite),
    Pestana(Rutas.PERFIL, Rutas.PERFIL, "Perfil", Icons.Outlined.Person, Icons.Filled.Person)
)

@Composable
fun UnifoodNavHost(navController: NavHostController = rememberNavController()) {
    val snackbar = remember { SnackbarHostState() }
    val entrada by navController.currentBackStackEntryAsState()
    val rutaActual = entrada?.destination?.route
    val mostrarBarra = PESTANAS.any { it.ruta == rutaActual }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            if (mostrarBarra) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp) {
                    PESTANAS.forEach { p ->
                        val seleccionada = rutaActual == p.ruta
                        NavigationBarItem(
                            selected = seleccionada,
                            onClick = { navController.irAPestana(p.destino) },
                            icon = { Icon(if (seleccionada) p.iconoSel else p.icono, contentDescription = null) },
                            label = { Text(p.etiqueta, fontWeight = if (seleccionada) FontWeight.Bold else FontWeight.Normal) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = TealOscuro,
                                selectedTextColor = TealOscuro,
                                indicatorColor = TealClaro,
                                unselectedIconColor = TextoSecundario,
                                unselectedTextColor = TextoSecundario
                            ),
                            modifier = Modifier.testTag("tab_${p.etiqueta}")
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(navController, startDestination = Rutas.INICIO, modifier = Modifier.padding(padding)) {
            composable(Rutas.INICIO) {
                HomeScreen(snackbar, onAbrirEstablecimiento = { navController.navigate(Rutas.detalle(it)) })
            }
            composable(
                Rutas.MAPA,
                arguments = listOf(navArgument("foco") { type = NavType.LongType; defaultValue = -1L })
            ) { backStack ->
                val foco = backStack.arguments?.getLong("foco")?.takeIf { it >= 0 }
                MapaScreen(foco, snackbar, onAbrirEstablecimiento = { navController.navigate(Rutas.detalle(it)) })
            }
            composable(Rutas.PEDIDOS) { PedidosScreen() }
            composable(Rutas.FAVORITOS) {
                FavoritosScreen(onAbrirEstablecimiento = { navController.navigate(Rutas.detalle(it)) })
            }
            composable(Rutas.PERFIL) { PerfilScreen() }
            composable(
                Rutas.DETALLE,
                arguments = listOf(navArgument(DetalleViewModel.ARG_ID) { type = NavType.LongType })
            ) {
                DetalleScreen(
                    onVolver = { navController.popBackStack() },
                    onVerEnMapa = { id -> navController.navigate(Rutas.mapa(id)) },
                    onPedidoCreado = {
                        navController.navigate(Rutas.PEDIDOS) {
                            popUpTo(navController.graph.findStartDestination().id)
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
    }
}

/** Navegación entre pestañas conservando el estado de cada una. */
private fun NavHostController.irAPestana(ruta: String) = navigate(ruta) {
    popUpTo(graph.findStartDestination().id) { saveState = true }
    launchSingleTop = true
    restoreState = true
}
