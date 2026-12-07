package com.example.unifood

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.StarHalf
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.unifood.ui.theme.DoradoMarca
import com.example.unifood.ui.theme.FondoHeader
import com.example.unifood.ui.theme.FondoPantalla
import com.example.unifood.ui.theme.RojoCerrada
import com.example.unifood.ui.theme.TealMarca
import com.example.unifood.ui.theme.VerdeAbierta
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val EstrellaColor = Color(0xFFF5B301)
private val BotonMenu = Color(0xFF1F6F7A)
private val filtrosCategoria = listOf("Desayuno", "Comida Mexicana", "Bebidas")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen() {
    val context = LocalContext.current
    val store = remember { AppStore(context) }
    val notifPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (!granted) Toast.makeText(context, "Permiso de notificaciones denegado", Toast.LENGTH_SHORT).show()
    }

    if (store.usuario == null) {
        LoginScreen(
            onLogin = { correo, pass -> store.login(correo, pass) },
            onRegistro = { nombre, correo, pass -> store.registrar(nombre, correo, pass) }
        )
        return
    }

    var busqueda by remember { mutableStateOf("") }
    var filtroAbierta by remember { mutableStateOf(false) }
    var filtroCerrada by remember { mutableStateOf(false) }
    var categoriasSeleccionadas by remember { mutableStateOf(setOf<String>()) }
    var rangoPrecio by remember { mutableStateOf(20f..160f) }
    var tabActual by remember { mutableIntStateOf(0) }
    var cafeteriaMenu by remember { mutableStateOf<Cafeteria?>(null) }
    var cafeteriaMapa by remember { mutableStateOf<Cafeteria?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val filtradas = SampleData.cafeterias.filter { c ->
        val matchNombre = c.nombre.contains(busqueda, ignoreCase = true)
        val matchEstado = when {
            filtroAbierta && !filtroCerrada -> c.abierta
            !filtroAbierta && filtroCerrada -> !c.abierta
            else -> true
        }
        val matchCategoria = categoriasSeleccionadas.isEmpty() || c.categorias.any { it in categoriasSeleccionadas }
        val matchPrecio = c.precioMin <= rangoPrecio.endInclusive.toInt() && c.precioMax >= rangoPrecio.start.toInt()
        matchNombre && matchEstado && matchCategoria && matchPrecio
    }
    val recomendados = SampleData.productos.sortedByDescending { it.calificacion }.take(4)

    Scaffold(
        containerColor = FondoPantalla,
        contentWindowInsets = WindowInsets(0.dp),
        bottomBar = { BarraInferior(tabActual) { tabActual = it } }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            when (tabActual) {
                0 -> {
                    Encabezado(
                        nombreUsuario = store.usuario?.nombre ?: "",
                        busqueda = busqueda,
                        onBusqueda = { busqueda = it },
                        filtroAbierta = filtroAbierta,
                        onToggleAbierta = { filtroAbierta = !filtroAbierta },
                        filtroCerrada = filtroCerrada,
                        onToggleCerrada = { filtroCerrada = !filtroCerrada },
                        categoriasSeleccionadas = categoriasSeleccionadas,
                        onToggleCategoria = { cat ->
                            categoriasSeleccionadas = if (cat in categoriasSeleccionadas) categoriasSeleccionadas - cat else categoriasSeleccionadas + cat
                        },
                        rangoPrecio = rangoPrecio,
                        onRangoPrecio = { rangoPrecio = it }
                    )
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item { Text("${filtradas.size} cafeterÃ­a(s) encontrada(s)", style = MaterialTheme.typography.labelLarge, color = Color(0xFF37474F)) }
                        items(filtradas, key = { it.id }) { cafeteria ->
                            CafeteriaCard(
                                cafeteria = cafeteria,
                                favorita = store.esFavorito(cafeteria.id),
                                miCalificacion = store.calificacionDe(cafeteria.id),
                                onFavorito = { store.toggleFavorito(cafeteria.id) },
                                onVerMenu = { cafeteriaMenu = cafeteria },
                                onUbicacion = { cafeteriaMapa = cafeteria; tabActual = 4 }
                            )
                        }
                        if (filtradas.isEmpty()) {
                            item { Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) { Text("No hay cafeterÃ­as con esos filtros", color = Color(0xFF37474F)) } }
                        }
                        item {
                            Spacer(Modifier.height(4.dp))
                            Text("Recomendaciones inteligentes", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Medium)
                            Text("Productos mejor calificados", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF455A64))
                        }
                        item {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                items(recomendados) { p -> ProductoCard(p, SampleData.cafeterias.find { it.id == p.cafeteriaId }?.nombre ?: "") }
                            }
                        }
                    }
                }
                1 -> PedidosScreen(store = store)
                2 -> FavoritosScreen(store = store, onVerMenu = { cafeteriaMenu = it }, onUbicacion = { cafeteriaMapa = it; tabActual = 4 })
                3 -> PerfilScreen(
                    store = store,
                    onToggleNotificaciones = { activo ->
                        store.setNotificaciones(activo)
                        if (activo && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    },
                    onLogout = { store.logout() }
                )
                4 -> MapaScreen(seleccionada = cafeteriaMapa, onSeleccionar = { cafeteriaMapa = it; cafeteriaMenu = it })
            }
        }
    }

    if (cafeteriaMenu != null) {
        val caf = cafeteriaMenu!!
        ModalBottomSheet(onDismissRequest = { cafeteriaMenu = null }, sheetState = sheetState, containerColor = Color.White) {
            MenuPedidoSheet(
                cafeteria = caf,
                productos = SampleData.productosDe(caf.id),
                esFavorita = store.esFavorito(caf.id),
                miCalificacion = store.calificacionDe(caf.id),
                onFavorito = { store.toggleFavorito(caf.id) },
                onCalificar = { estrellas -> store.calificar(caf.id, estrellas) },
                onVerUbicacion = { cafeteriaMapa = caf; cafeteriaMenu = null; tabActual = 4 },
                onConfirmar = { pedido ->
                    store.agregarPedido(pedido)
                    cafeteriaMenu = null
                    tabActual = 1
                    if (store.notificacionesActivas && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        notifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                    Toast.makeText(context, "Pedido confirmado", Toast.LENGTH_SHORT).show()
                }
            )
        }
    }
}

@Composable
private fun LoginScreen(onLogin: (String, String) -> String?, onRegistro: (String, String, String) -> String?) {
    var modoRegistro by remember { mutableStateOf(false) }
    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier.fillMaxSize().background(FondoHeader).padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.size(72.dp).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.Restaurant, contentDescription = null, tint = TealMarca, modifier = Modifier.size(36.dp))
        }
        Spacer(Modifier.height(12.dp))
        Text(buildAnnotatedString {
            withStyle(SpanStyle(color = TealMarca, fontWeight = FontWeight.Bold)) { append("Uni") }
            withStyle(SpanStyle(color = DoradoMarca, fontWeight = FontWeight.Bold)) { append("Food") }
        }, fontSize = 36.sp)
        Text("Pide en tu campus", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF37474F))
        Spacer(Modifier.height(28.dp))

        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(if (modoRegistro) "Crear cuenta" else "Iniciar sesiÃ³n", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                if (modoRegistro) {
                    OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
                OutlinedTextField(value = correo, onValueChange = { correo = it }, label = { Text("Correo") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("ContraseÃ±a") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                if (error != null) Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                Button(
                    onClick = {
                        error = when {
                            modoRegistro && nombre.isBlank() -> "Ingresa tu nombre"
                            !correo.contains("@") -> "Ingresa un correo vÃ¡lido"
                            password.length < 4 -> "La contraseÃ±a debe tener al menos 4 caracteres"
                            modoRegistro -> onRegistro(nombre, correo, password)
                            else -> onLogin(correo, password)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TealMarca, contentColor = Color.White)
                ) { Text(if (modoRegistro) "Registrarme" else "Entrar") }
                TextButton(onClick = { modoRegistro = !modoRegistro; error = null }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    Text(if (modoRegistro) "Â¿Ya tienes cuenta? Inicia sesiÃ³n" else "Â¿No tienes cuenta? RegÃ­strate", color = TealMarca)
                }
            }
        }
    }
}

@Composable
private fun Encabezado(
    nombreUsuario: String,
    busqueda: String,
    onBusqueda: (String) -> Unit,
    filtroAbierta: Boolean,
    onToggleAbierta: () -> Unit,
    filtroCerrada: Boolean,
    onToggleCerrada: () -> Unit,
    categoriasSeleccionadas: Set<String>,
    onToggleCategoria: (String) -> Unit,
    rangoPrecio: ClosedFloatingPointRange<Float>,
    onRangoPrecio: (ClosedFloatingPointRange<Float>) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth().background(FondoHeader).statusBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Restaurant, contentDescription = null, tint = TealMarca)
            }
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text(buildAnnotatedString {
                    withStyle(SpanStyle(color = TealMarca, fontWeight = FontWeight.Bold)) { append("Uni") }
                    withStyle(SpanStyle(color = DoradoMarca, fontWeight = FontWeight.Bold)) { append("Food") }
                }, fontSize = 28.sp)
                Text("Hola, ${nombreUsuario.substringBefore(" ")}", style = MaterialTheme.typography.bodySmall, color = Color(0xFF37474F))
            }
        }

        OutlinedTextField(
            value = busqueda, onValueChange = onBusqueda,
            placeholder = { Text("Buscar cafeterÃ­a por nombre...", color = Color(0xFF546E7A)) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = TealMarca) },
            singleLine = true, shape = RoundedCornerShape(28.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White, unfocusedContainerColor = Color.White,
                focusedBorderColor = TealMarca, unfocusedBorderColor = Color(0xFF90A4AE),
                focusedTextColor = Color(0xFF102027), unfocusedTextColor = Color(0xFF102027)
            ),
            modifier = Modifier.fillMaxWidth()
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item { FiltroChipClaro("Abierta", filtroAbierta, onToggleAbierta) }
            item { FiltroChipClaro("Cerrada", filtroCerrada, onToggleCerrada) }
            items(filtrosCategoria) { cat -> FiltroChipClaro(cat, cat in categoriasSeleccionadas) { onToggleCategoria(cat) } }
        }

        Column {
            Text("Rango de precio: \$${rangoPrecio.start.toInt()} - \$${rangoPrecio.endInclusive.toInt()}", style = MaterialTheme.typography.labelLarge, color = Color(0xFF102027))
            RangeSlider(value = rangoPrecio, onValueChange = onRangoPrecio, valueRange = 0f..200f, steps = 19,
                colors = SliderDefaults.colors(thumbColor = TealMarca, activeTrackColor = TealMarca, inactiveTrackColor = Color(0xFFB0BEC5)))
        }
    }
}

@Composable
private fun FiltroChipClaro(texto: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(texto, color = if (selected) Color.White else Color(0xFF102027)) },
        leadingIcon = if (selected) { { Icon(Icons.Filled.Check, null, Modifier.size(16.dp), tint = Color.White) } } else null,
        colors = FilterChipDefaults.filterChipColors(
            containerColor = Color.White,
            selectedContainerColor = TealMarca,
            labelColor = Color(0xFF102027),
            selectedLabelColor = Color.White
        ),
        border = FilterChipDefaults.filterChipBorder(enabled = true, selected = selected, borderColor = Color(0xFF78909C), selectedBorderColor = TealMarca)
    )
}

@Composable
private fun CafeteriaCard(
    cafeteria: Cafeteria,
    favorita: Boolean,
    miCalificacion: Int,
    onFavorito: () -> Unit,
    onVerMenu: () -> Unit,
    onUbicacion: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)) {
        Row(modifier = Modifier.padding(8.dp)) {
            FotoPlaceholder(color = Color(cafeteria.color), icono = Icons.Filled.Restaurant,
                modifier = Modifier.size(width = 96.dp, height = 132.dp).clip(RoundedCornerShape(12.dp)))
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(cafeteria.nombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    IconButton(onClick = onFavorito, modifier = Modifier.size(32.dp)) {
                        Icon(if (favorita) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder, contentDescription = "Favorito",
                            tint = if (favorita) Color(0xFFE53935) else Color(0xFF546E7A))
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Estrellas(cafeteria.calificacion)
                    Spacer(Modifier.width(4.dp))
                    Text("${"%.1f".format(cafeteria.calificacion)} (${cafeteria.resenas})", style = MaterialTheme.typography.bodySmall, color = Color(0xFF37474F))
                }
                if (miCalificacion > 0) Text("Tu calificaciÃ³n: $miCalificacion â˜…", style = MaterialTheme.typography.labelSmall, color = DoradoMarca)
                Row(verticalAlignment = Alignment.Top) {
                    Icon(Icons.Filled.Place, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color(0xFF546E7A))
                    Spacer(Modifier.width(4.dp))
                    Text(cafeteria.direccion, style = MaterialTheme.typography.bodySmall, maxLines = 2, color = Color(0xFF37474F))
                }
                Text("$${cafeteria.precioMin} - $${cafeteria.precioMax}", style = MaterialTheme.typography.bodySmall, color = Color(0xFF37474F))
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(if (cafeteria.abierta) "Abierta" else "Cerrada",
                        color = if (cafeteria.abierta) VerdeAbierta else RojoCerrada, fontWeight = FontWeight.Medium)
                    Row {
                        TextButton(onClick = onUbicacion, contentPadding = PaddingValues(horizontal = 8.dp)) {
                            Icon(Icons.Filled.Map, null, modifier = Modifier.size(16.dp), tint = TealMarca)
                            Spacer(Modifier.width(2.dp))
                            Text("UbicaciÃ³n", color = TealMarca, style = MaterialTheme.typography.labelMedium)
                        }
                        Button(onClick = onVerMenu,
                            colors = ButtonDefaults.buttonColors(containerColor = BotonMenu, contentColor = Color.White),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp), modifier = Modifier.height(36.dp)) {
                            Text("Ver menÃº")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductoCard(producto: Producto, nombreCafeteria: String) {
    Card(modifier = Modifier.width(160.dp), shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)) {
        Column {
            FotoPlaceholder(color = Color(producto.color), icono = Icons.Filled.Fastfood, modifier = Modifier.fillMaxWidth().height(90.dp))
            Column(modifier = Modifier.padding(8.dp)) {
                Text(producto.nombre, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1)
                Text("$${producto.precio}", style = MaterialTheme.typography.bodySmall, color = TealMarca, fontWeight = FontWeight.SemiBold)
                Estrellas(producto.calificacion, tamano = 14.dp)
                Text(nombreCafeteria, style = MaterialTheme.typography.labelSmall, maxLines = 1, color = Color(0xFF546E7A))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MenuPedidoSheet(
    cafeteria: Cafeteria,
    productos: List<Producto>,
    esFavorita: Boolean,
    miCalificacion: Int,
    onFavorito: () -> Unit,
    onCalificar: (Int) -> Unit,
    onVerUbicacion: () -> Unit,
    onConfirmar: (Pedido) -> Unit
) {
    var productoSeleccionado by remember { mutableStateOf(productos.first()) }
    var cantidad by remember { mutableIntStateOf(1) }
    val opcionesEntrega = listOf("RecolecciÃ³n en sitio", "Entrega")
    var entregaSeleccionada by remember { mutableStateOf(opcionesEntrega[0]) }
    var mostrarTimePicker by remember { mutableStateOf(false) }
    val timePickerState = rememberTimePickerState(initialHour = 13, initialMinute = 30, is24Hour = true)
    var programar by remember { mutableStateOf(false) }
    var mostrarDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = System.currentTimeMillis() + 86_400_000L)
    var fechaSeleccionadaMillis by remember { mutableStateOf<Long?>(null) }
    val metodosPago = listOf("Tarjeta guardada", "Efectivo", "Transferencia")
    var metodoPago by remember { mutableStateOf(metodosPago[0]) }
    var pagoExpandido by remember { mutableStateOf(false) }

    val total = productoSeleccionado.precio * cantidad
    val horaTexto = "%02d:%02d".format(timePickerState.hour, timePickerState.minute)
    val fechaTexto = fechaSeleccionadaMillis?.let { formatDate(it) } ?: "Seleccionar fecha"

    Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {

        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(cafeteria.nombre, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Text(cafeteria.direccion, style = MaterialTheme.typography.bodySmall, color = Color(0xFF546E7A))
                Text(if (cafeteria.abierta) "Abierta ahora" else "Cerrada", color = if (cafeteria.abierta) VerdeAbierta else RojoCerrada, style = MaterialTheme.typography.labelLarge)
            }
            IconButton(onClick = onFavorito) {
                Icon(if (esFavorita) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder, contentDescription = "Favorito",
                    tint = if (esFavorita) Color(0xFFE53935) else Color(0xFF546E7A), modifier = Modifier.size(28.dp))
            }
        }

        // CalificaciÃ³n del lugar
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFF7FBFC)), shape = RoundedCornerShape(12.dp)) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Califica este lugar", fontWeight = FontWeight.Medium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    (1..5).forEach { i ->
                        IconButton(onClick = { onCalificar(i) }, modifier = Modifier.size(36.dp)) {
                            Icon(if (i <= miCalificacion) Icons.Filled.Star else Icons.Filled.StarBorder, contentDescription = "$i estrellas",
                                tint = EstrellaColor, modifier = Modifier.size(28.dp))
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(if (miCalificacion > 0) "Tu calificaciÃ³n: $miCalificacion" else "Toca una estrella", style = MaterialTheme.typography.bodySmall, color = Color(0xFF546E7A))
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onVerUbicacion) {
                Icon(Icons.Filled.Place, null, tint = TealMarca); Spacer(Modifier.width(6.dp)); Text("Ver ubicaciÃ³n", color = TealMarca)
            }
        }

        HorizontalDivider()
        Text("MenÃº", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        productos.forEach { p ->
            val selected = productoSeleccionado.id == p.id
            Card(
                onClick = { productoSeleccionado = p },
                colors = CardDefaults.cardColors(containerColor = if (selected) Color(0xFFE0F2F1) else Color(0xFFFAFAFA)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = selected, onClick = { productoSeleccionado = p })
                    Column(Modifier.weight(1f)) {
                        Text(p.nombre, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal, color = Color(0xFF102027))
                        Text(p.descripcion, style = MaterialTheme.typography.bodySmall, color = Color(0xFF546E7A))
                    }
                    Text("$${p.precio}", fontWeight = FontWeight.SemiBold, color = TealMarca)
                }
            }
        }

        HorizontalDivider()
        Text("Cantidad", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
        Row(verticalAlignment = Alignment.CenterVertically) {
            FilledTonalIconButton(onClick = { if (cantidad > 1) cantidad-- }, enabled = cantidad > 1) { Icon(Icons.Filled.Remove, contentDescription = "Disminuir") }
            Text("$cantidad", modifier = Modifier.widthIn(min = 48.dp), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
            FilledTonalIconButton(onClick = { if (cantidad < 10) cantidad++ }, enabled = cantidad < 10) { Icon(Icons.Filled.Add, contentDescription = "Aumentar") }
            Spacer(Modifier.width(12.dp))
            Text("Total: $${total}", style = MaterialTheme.typography.titleMedium, color = TealMarca, fontWeight = FontWeight.Bold)
        }

        HorizontalDivider()
        Text("Forma de entrega", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
        opcionesEntrega.forEach { opcion ->
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().heightIn(min = 40.dp)) {
                RadioButton(selected = entregaSeleccionada == opcion, onClick = { entregaSeleccionada = opcion })
                Spacer(Modifier.width(4.dp)); Text(opcion, color = Color(0xFF102027))
            }
        }

        HorizontalDivider()
        Text("Hora estimada", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
        OutlinedButton(onClick = { mostrarTimePicker = true }) { Text("Hora: $horaTexto", color = TealMarca) }

        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Programar con anticipaciÃ³n", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
                Text("Elige una fecha para otro dÃ­a", style = MaterialTheme.typography.bodySmall, color = Color(0xFF546E7A))
            }
            Switch(checked = programar, onCheckedChange = { programar = it })
        }
        if (programar) { OutlinedButton(onClick = { mostrarDatePicker = true }) { Text("Fecha: $fechaTexto", color = TealMarca) } }

        HorizontalDivider()
        Text("MÃ©todo de pago", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
        ExposedDropdownMenuBox(expanded = pagoExpandido, onExpandedChange = { pagoExpandido = !pagoExpandido }) {
            OutlinedTextField(value = metodoPago, onValueChange = {}, readOnly = true, label = { Text("Selecciona mÃ©todo") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = pagoExpandido) },
                modifier = Modifier.menuAnchor().fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = TealMarca, focusedLabelColor = TealMarca))
            ExposedDropdownMenu(expanded = pagoExpandido, onDismissRequest = { pagoExpandido = false }) {
                metodosPago.forEach { metodo ->
                    DropdownMenuItem(text = { Text(metodo) }, onClick = { metodoPago = metodo; pagoExpandido = false })
                }
            }
        }

        if (!cafeteria.abierta) {
            Text("Esta cafeterÃ­a estÃ¡ cerrada por ahora. Puedes programar tu pedido.", color = RojoCerrada, style = MaterialTheme.typography.bodySmall)
        }

        Button(
            onClick = {
                val fechaFinal = if (programar && fechaSeleccionadaMillis != null) fechaTexto else "Hoy"
                onConfirmar(Pedido(
                    id = System.currentTimeMillis(), cafeteria = cafeteria.nombre, producto = productoSeleccionado.nombre,
                    cantidad = cantidad, total = total, entrega = entregaSeleccionada,
                    hora = horaTexto, fecha = fechaFinal, metodoPago = metodoPago, estado = EstadoPedido.RECIBIDO
                ))
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = TealMarca, contentColor = Color.White),
            enabled = (!programar || fechaSeleccionadaMillis != null)
        ) { Text("Confirmar y pagar  â€¢  $${total}", fontWeight = FontWeight.SemiBold) }
        Spacer(Modifier.height(16.dp))
    }

    if (mostrarTimePicker) {
        AlertDialog(onDismissRequest = { mostrarTimePicker = false },
            confirmButton = { TextButton(onClick = { mostrarTimePicker = false }) { Text("OK") } },
            dismissButton = { TextButton(onClick = { mostrarTimePicker = false }) { Text("Cancelar") } },
            text = { TimePicker(state = timePickerState) })
    }
    if (mostrarDatePicker) {
        DatePickerDialog(onDismissRequest = { mostrarDatePicker = false },
            confirmButton = { TextButton(onClick = { fechaSeleccionadaMillis = datePickerState.selectedDateMillis; mostrarDatePicker = false }) { Text("OK") } },
            dismissButton = { TextButton(onClick = { mostrarDatePicker = false }) { Text("Cancelar") } }) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun PedidosScreen(store: AppStore) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Mis pedidos", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        if (store.pedidos.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("AÃºn no tienes pedidos.\nExplora cafeterÃ­as y haz tu primer pedido.", color = Color(0xFF546E7A), textAlign = TextAlign.Center)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 16.dp)) {
                items(store.pedidos, key = { it.id }) { pedido ->
                    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(2.dp)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(pedido.cafeteria, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                EstadoChip(pedido.estado)
                            }
                            Text("${pedido.cantidad} x ${pedido.producto}", style = MaterialTheme.typography.bodyMedium)
                            Text("${pedido.entrega} â€¢ ${pedido.hora} â€¢ ${pedido.fecha}", style = MaterialTheme.typography.bodySmall, color = Color(0xFF546E7A))
                            Text("Pago: ${pedido.metodoPago}", style = MaterialTheme.typography.bodySmall, color = Color(0xFF546E7A))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Total: $${pedido.total}", color = TealMarca, fontWeight = FontWeight.Bold)
                                if (pedido.estado != EstadoPedido.ENTREGADO) {
                                    TextButton(onClick = { store.avanzarEstado(pedido.id) }) { Text("Actualizar estado", color = TealMarca) }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EstadoChip(estado: EstadoPedido) {
    val color = when (estado) {
        EstadoPedido.RECIBIDO -> Color(0xFF1565C0)
        EstadoPedido.EN_PREPARACION -> Color(0xFFEF6C00)
        EstadoPedido.LISTO -> VerdeAbierta
        EstadoPedido.ENTREGADO -> Color(0xFF546E7A)
    }
    Surface(color = color.copy(alpha = 0.12f), shape = RoundedCornerShape(50)) {
        Text(estado.etiqueta, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            color = color, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun FavoritosScreen(store: AppStore, onVerMenu: (Cafeteria) -> Unit, onUbicacion: (Cafeteria) -> Unit) {
    val favs = SampleData.cafeterias.filter { it.id in store.favoritos }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Favoritos", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        if (favs.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No tienes cafeterÃ­as favoritas.\nMarca el corazÃ³n en Inicio.", color = Color(0xFF546E7A), textAlign = TextAlign.Center)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(favs, key = { it.id }) { cafeteria ->
                    CafeteriaCard(cafeteria = cafeteria, favorita = true, miCalificacion = store.calificacionDe(cafeteria.id),
                        onFavorito = { store.toggleFavorito(cafeteria.id) }, onVerMenu = { onVerMenu(cafeteria) }, onUbicacion = { onUbicacion(cafeteria) })
                }
            }
        }
    }
}

@Composable
private fun PerfilScreen(store: AppStore, onToggleNotificaciones: (Boolean) -> Unit, onLogout: () -> Unit) {
    val usuario = store.usuario
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Perfil", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(48.dp).clip(CircleShape).background(FondoHeader), contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.Person, contentDescription = null, tint = TealMarca)
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(usuario?.nombre ?: "", fontWeight = FontWeight.Medium)
                    Text(usuario?.correo ?: "", style = MaterialTheme.typography.bodySmall, color = Color(0xFF546E7A))
                }
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Notificaciones del pedido", fontWeight = FontWeight.Medium)
                    Text(if (store.notificacionesActivas) "RecibirÃ¡s avisos del estado" else "Notificaciones desactivadas",
                        style = MaterialTheme.typography.bodySmall, color = Color(0xFF546E7A))
                }
                Switch(checked = store.notificacionesActivas, onCheckedChange = onToggleNotificaciones)
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Resumen", fontWeight = FontWeight.Medium)
                Text("Pedidos realizados: ${store.pedidos.size}", style = MaterialTheme.typography.bodySmall, color = Color(0xFF546E7A))
                Text("Favoritos: ${store.favoritos.size}", style = MaterialTheme.typography.bodySmall, color = Color(0xFF546E7A))
            }
        }

        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) { Text("Cerrar sesiÃ³n", color = TealMarca) }
    }
}

@Composable
private fun MapaScreen(seleccionada: Cafeteria?, onSeleccionar: (Cafeteria) -> Unit) {
    val context = LocalContext.current
    var seleccion by remember { mutableStateOf(seleccionada) }
    LaunchedEffect(seleccionada?.id) { if (seleccionada != null) seleccion = seleccionada }

    Column(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxWidth().background(FondoHeader).padding(16.dp)) {
            Text("Mapa de cafeterÃ­as", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Text("Establecimientos registrados en el campus (vista en tiempo real)", style = MaterialTheme.typography.bodySmall, color = Color(0xFF37474F))
        }
        Box(Modifier.fillMaxWidth().weight(1f)) {
            AndroidView(
                factory = { ctx ->
                    Configuration.getInstance().load(ctx, ctx.getSharedPreferences("osmdroid", Context.MODE_PRIVATE))
                    Configuration.getInstance().userAgentValue = ctx.packageName
                    MapView(ctx).apply {
                        setTileSource(TileSourceFactory.MAPNIK)
                        setMultiTouchControls(true)
                        controller.setZoom(17.5)
                        controller.setCenter(GeoPoint(24.7282, -107.3832))
                    }
                },
                update = { map ->
                    map.overlays.clear()
                    SampleData.cafeterias.forEach { caf ->
                        val marker = Marker(map)
                        marker.position = GeoPoint(caf.lat, caf.lng)
                        marker.title = caf.nombre
                        marker.subDescription = (if (caf.abierta) "Abierta" else "Cerrada") + " â€¢ " + caf.direccion
                        marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                        marker.setOnMarkerClickListener { _, _ ->
                            seleccion = caf
                            map.controller.animateTo(GeoPoint(caf.lat, caf.lng))
                            marker.showInfoWindow()
                            true
                        }
                        map.overlays.add(marker)
                    }
                    val focus = seleccion
                    if (focus != null) {
                        map.controller.animateTo(GeoPoint(focus.lat, focus.lng))
                    }
                    map.invalidate()
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        val caf = seleccion
        Card(modifier = Modifier.fillMaxWidth().padding(12.dp), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(4.dp)) {
            if (caf == null) {
                Text("Toca un marcador para ver el establecimiento.", modifier = Modifier.padding(16.dp), color = Color(0xFF546E7A))
            } else {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(caf.nombre, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleMedium)
                    Text(caf.direccion, style = MaterialTheme.typography.bodySmall, color = Color(0xFF546E7A))
                    Text(if (caf.abierta) "Abierta ahora" else "Cerrada", color = if (caf.abierta) VerdeAbierta else RojoCerrada, fontWeight = FontWeight.Medium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = {
                            val uri = Uri.parse("geo:${caf.lat},${caf.lng}?q=${caf.lat},${caf.lng}(${Uri.encode(caf.nombre)})")
                            context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                        }) { Text("Abrir en Maps", color = TealMarca) }
                        Button(onClick = { onSeleccionar(caf) }, colors = ButtonDefaults.buttonColors(containerColor = TealMarca, contentColor = Color.White)) { Text("Ver menÃº") }
                    }
                }
            }
        }
    }
}

@Composable
private fun Estrellas(calificacion: Double, tamano: Dp = 16.dp) {
    Row {
        for (i in 1..5) {
            val icono = when {
                calificacion >= i -> Icons.Filled.Star
                calificacion >= i - 0.5 -> Icons.Filled.StarHalf
                else -> Icons.Filled.StarBorder
            }
            Icon(icono, contentDescription = null, tint = EstrellaColor, modifier = Modifier.size(tamano))
        }
    }
}

@Composable
private fun FotoPlaceholder(color: Color, icono: ImageVector, modifier: Modifier = Modifier) {
    Box(modifier = modifier.background(Brush.linearGradient(listOf(color, color.copy(alpha = 0.6f)))), contentAlignment = Alignment.Center) {
        Icon(icono, contentDescription = null, tint = Color.White.copy(alpha = 0.9f), modifier = Modifier.size(32.dp))
    }
}

@Composable
private fun BarraInferior(tabActual: Int, onTab: (Int) -> Unit) {
    val items = listOf(
        "Inicio" to Icons.Filled.Home,
        "Pedidos" to Icons.Outlined.Receipt,
        "Favoritos" to Icons.Outlined.FavoriteBorder,
        "Perfil" to Icons.Outlined.Person,
        "Mapa" to Icons.Filled.Map
    )
    NavigationBar(containerColor = Color.White) {
        items.forEachIndexed { index, (etiqueta, icono) ->
            NavigationBarItem(selected = tabActual == index, onClick = { onTab(index) },
                icon = { Icon(icono, contentDescription = etiqueta) }, label = { Text(etiqueta, maxLines = 1) },
                colors = NavigationBarItemDefaults.colors(indicatorColor = Color(0xFFD9ECF4), selectedIconColor = TealMarca, selectedTextColor = TealMarca, unselectedIconColor = Color(0xFF546E7A), unselectedTextColor = Color(0xFF546E7A)))
        }
    }
}

private fun formatDate(millis: Long): String {
    val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    sdf.timeZone = java.util.TimeZone.getTimeZone("UTC")
    return sdf.format(Date(millis))
}

