package com.example.unifood.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.unifood.domain.CATEGORIAS
import com.example.unifood.domain.Filtros
import com.example.unifood.domain.Producto
import com.example.unifood.ui.AppViewModelProvider
import com.example.unifood.ui.components.EstablecimientoCard
import com.example.unifood.ui.components.EstadoVacio
import com.example.unifood.ui.components.Estrellas
import com.example.unifood.ui.components.FotoPlaceholder
import com.example.unifood.ui.theme.DoradoMarca
import com.example.unifood.ui.theme.TealMarca
import com.example.unifood.ui.theme.TealOscuro
import com.example.unifood.ui.theme.TextoPrincipal
import com.example.unifood.ui.theme.TextoSecundario
import com.example.unifood.ui.theme.VerdeAbierta

@Composable
fun HomeScreen(
    snackbar: SnackbarHostState,
    onAbrirEstablecimiento: (Long) -> Unit,
    viewModel: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.mensajes.collect { snackbar.showSnackbar(it) } }
    HomeContent(
        state = state,
        acciones = AccionesHome(
            onBusqueda = viewModel::onBusqueda,
            onToggleAbiertas = viewModel::onToggleAbiertas,
            onToggleCerradas = viewModel::onToggleCerradas,
            onToggleFavoritos = viewModel::onToggleFavoritos,
            onToggleCategoria = viewModel::onToggleCategoria,
            onRangoPrecio = viewModel::onRangoPrecio,
            onLimpiar = viewModel::limpiarFiltros,
            onFavorito = viewModel::alternarFavorito,
            onAbrir = onAbrirEstablecimiento
        )
    )
}

data class AccionesHome(
    val onBusqueda: (String) -> Unit = {},
    val onToggleAbiertas: () -> Unit = {},
    val onToggleCerradas: () -> Unit = {},
    val onToggleFavoritos: () -> Unit = {},
    val onToggleCategoria: (String) -> Unit = {},
    val onRangoPrecio: (Int, Int) -> Unit = { _, _ -> },
    val onLimpiar: () -> Unit = {},
    val onFavorito: (Long) -> Unit = {},
    val onAbrir: (Long) -> Unit = {}
)

@Composable
fun HomeContent(state: HomeUiState, acciones: AccionesHome) {
    Column(Modifier.fillMaxSize()) {
        Encabezado(state.nombreUsuario, state.filtros, acciones)
        if (state.cargando) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            return@Column
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize().testTag("lista_establecimientos"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(8.dp).clip(CircleShape).background(VerdeAbierta))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "${state.establecimientos.size} de ${state.totalRegistrados} establecimientos · en vivo",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextoSecundario,
                        modifier = Modifier.testTag("contador")
                    )
                }
            }
            if (state.establecimientos.isEmpty()) {
                item {
                    EstadoVacio(
                        icono = Icons.Filled.SearchOff,
                        titulo = "No hay cafeterías con esos filtros",
                        mensaje = "Prueba con otra búsqueda o limpia los filtros.",
                        modifier = Modifier.height(320.dp)
                    ) { FilledTonalButton(onClick = acciones.onLimpiar) { Text("Limpiar filtros") } }
                }
            }
            items(state.establecimientos, key = { it.id }) { est ->
                EstablecimientoCard(
                    establecimiento = est,
                    onVerMenu = { acciones.onAbrir(est.id) },
                    onFavorito = { acciones.onFavorito(est.id) }
                )
            }
            if (state.populares.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(4.dp))
                    Text("Recomendaciones", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    Text("Lo más pedido en el campus", style = MaterialTheme.typography.bodyMedium, color = TextoSecundario)
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(state.populares, key = { it.id }) { p ->
                            ProductoCard(p) { acciones.onAbrir(p.establecimientoId) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Encabezado(nombre: String, filtros: Filtros, acciones: AccionesHome) {
    var mostrarPrecio by rememberSaveable { mutableStateOf(false) }
    val precioActivo = filtros.precioMin > 0 || filtros.precioMax < 200

    Column(
        Modifier
            .fillMaxWidth()
            .background(TealOscuro, RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Restaurant, null, tint = TealMarca)
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    buildAnnotatedString {
                        withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.Bold)) { append("Uni") }
                        withStyle(SpanStyle(color = DoradoMarca, fontWeight = FontWeight.Bold)) { append("Food") }
                    },
                    fontSize = 26.sp
                )
                if (nombre.isNotBlank()) {
                    Text("Hola, $nombre 👋", color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = filtros.texto,
                onValueChange = acciones.onBusqueda,
                placeholder = { Text("Buscar cafetería o categoría…") },
                leadingIcon = { Icon(Icons.Filled.Search, null) },
                trailingIcon = if (filtros.texto.isNotEmpty()) {
                    { IconButton(onClick = { acciones.onBusqueda("") }) { Icon(Icons.Filled.Clear, "Borrar búsqueda") } }
                } else null,
                singleLine = true,
                shape = RoundedCornerShape(28.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = DoradoMarca,
                    unfocusedBorderColor = Color.Transparent
                ),
                modifier = Modifier.weight(1f).testTag("campo_busqueda")
            )
            Spacer(Modifier.width(8.dp))
            IconButton(
                onClick = { mostrarPrecio = !mostrarPrecio },
                modifier = Modifier.size(48.dp).clip(CircleShape).background(if (mostrarPrecio) DoradoMarca else Color.White)
            ) {
                BadgedBox(badge = { if (precioActivo) Badge(containerColor = TealMarca) }) {
                    Icon(Icons.Filled.Tune, contentDescription = "Filtro de precio", tint = TextoPrincipal)
                }
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item { Chip("Abierta", filtros.abiertas, acciones.onToggleAbiertas) }
            item { Chip("Cerrada", filtros.cerradas, acciones.onToggleCerradas) }
            item { Chip("Favoritos", filtros.soloFavoritos, acciones.onToggleFavoritos, Icons.Filled.Favorite) }
            items(CATEGORIAS) { c -> Chip(c, c in filtros.categorias, { acciones.onToggleCategoria(c) }) }
        }

        AnimatedVisibility(mostrarPrecio) {
            Column {
                Text(
                    "Rango de precio: \$${filtros.precioMin} – \$${filtros.precioMax}",
                    color = Color.White, style = MaterialTheme.typography.labelLarge
                )
                RangeSlider(
                    value = filtros.precioMin.toFloat()..filtros.precioMax.toFloat(),
                    onValueChange = { acciones.onRangoPrecio(it.start.toInt(), it.endInclusive.toInt()) },
                    valueRange = 0f..200f,
                    steps = 19,
                    colors = SliderDefaults.colors(
                        thumbColor = DoradoMarca,
                        activeTrackColor = DoradoMarca,
                        inactiveTrackColor = Color.White.copy(alpha = 0.35f),
                        activeTickColor = TealOscuro,
                        inactiveTickColor = Color.White
                    )
                )
                TextButton(onClick = { acciones.onRangoPrecio(0, 200) }) { Text("Restablecer precio", color = Color.White) }
            }
        }
    }
}

/** Chip de alto contraste: blanco cuando está inactivo, dorado con ✓ cuando está activo. */
@Composable
private fun Chip(texto: String, seleccionado: Boolean, onClick: () -> Unit, icono: androidx.compose.ui.graphics.vector.ImageVector? = null) {
    FilterChip(
        selected = seleccionado,
        onClick = onClick,
        label = { Text(texto, fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Medium) },
        leadingIcon = when {
            seleccionado -> { { Icon(Icons.Filled.Check, null, Modifier.size(18.dp)) } }
            icono != null -> { { Icon(icono, null, Modifier.size(16.dp)) } }
            else -> null
        },
        shape = RoundedCornerShape(50),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = Color.White,
            labelColor = TextoPrincipal,
            iconColor = TealMarca,
            selectedContainerColor = DoradoMarca,
            selectedLabelColor = TextoPrincipal,
            selectedLeadingIconColor = TextoPrincipal
        ),
        border = null,
        modifier = Modifier.testTag("chip_$texto")
    )
}

@Composable
private fun ProductoCard(producto: Producto, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.width(160.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        FotoPlaceholder(Color(producto.colorArgb), Icons.Filled.Fastfood, Modifier.fillMaxWidth().height(90.dp))
        Column(Modifier.padding(10.dp)) {
            Text(producto.nombre, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("\$${producto.precio}", style = MaterialTheme.typography.titleSmall, color = TealMarca, fontWeight = FontWeight.Bold)
            Estrellas(producto.calificacion, 14.dp)
            Text(producto.establecimientoNombre, style = MaterialTheme.typography.labelSmall, color = TextoSecundario, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
