package com.example.unifood.ui.favoritos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.unifood.ui.AppViewModelProvider
import com.example.unifood.ui.components.EstablecimientoCard
import com.example.unifood.ui.components.EstadoVacio
import com.example.unifood.ui.components.TituloPantalla
import com.example.unifood.ui.theme.TextoSecundario

@Composable
fun FavoritosScreen(
    onAbrirEstablecimiento: (Long) -> Unit,
    viewModel: FavoritosViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize()) {
        TituloPantalla("Mis favoritos", "${state.favoritos.size} guardado(s)")
        if (!state.cargando && state.favoritos.isEmpty()) {
            EstadoVacio(
                Icons.Filled.FavoriteBorder,
                "Aún no tienes favoritos",
                "Toca el corazón de una cafetería para guardarla aquí."
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { Text("Acceso rápido a tus lugares preferidos", color = TextoSecundario) }
                items(state.favoritos, key = { it.id }) { est ->
                    EstablecimientoCard(
                        establecimiento = est,
                        onVerMenu = { onAbrirEstablecimiento(est.id) },
                        onFavorito = { viewModel.quitar(est.id) }
                    )
                }
            }
        }
    }
}
