package com.example.unifood

import android.Manifest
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
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.unifood.ui.theme.DoradoMarca
import com.example.unifood.ui.theme.FondoHeader
import com.example.unifood.ui.theme.FondoPantalla
import com.example.unifood.ui.theme.RojoCerrada
import com.example.unifood.ui.theme.TealMarca
import com.example.unifood.ui.theme.VerdeAbierta
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val EstrellaColor = Color(0xFFF5B301)
private val BotonMenu = Color(0xFFCDE7F0)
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
    var cafeteriaSeleccionada by remember { mutableStateOf<Cafeteria?>(null) }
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
                        item { Text("${filtradas.size} cafetería(s) encontrada(s)", style = MaterialTheme.typography.labelLarge, color = Color.Gray) }
                        items(filtradas, key = { it.id }) { cafeteria ->
                            CafeteriaCard(
                                cafeteria = cafeteria,
                                favorita = store.esFavorito(cafeteria.id),
                                onFavorito = { store.toggleFavorito(cafeteria.id) },
                                onVerMenu = { cafeteriaSeleccionada = cafeteria }
                            )
                        }
                        if (filtradas.isEmpty()) {
                            item { Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) { Text("No hay cafeterías con esos filtros") } }
                        }
                        item {
                            Spacer(Modifier.height(4.dp))
                            Text("Recomendaciones inteligentes", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Medium)
                            Text("Productos mejor calificados", style = MaterialTheme.typography.bodyMedium)
                        }
                        item {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                items(recomendados) { p -> ProductoCard(p, SampleData.cafeterias.find { it.id == p.cafeteriaId }?.nombre ?: "") }
                            }
                        }
                    }
                }
                1 -> PedidosScreen(store = store)
                2 -> FavoritosScreen(store = store, onVerMenu = { cafeteriaSeleccionada = it })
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
            }
        }
    }

    if (cafeteriaSeleccionada != null) {
        ModalBottomSheet(onDismissRequest = { cafeteriaSeleccionada = null }, sheetState = sheetState, containerColor = Color.White) {
            PedidoSheet(
                cafeteria = cafeteriaSeleccionada!!,
                productos = SampleData.productosDe(cafeteriaSeleccionada!!.id),
                onConfirmar = { pedido ->
                    store.agregarPedido(pedido)
                    cafeteriaSeleccionada = null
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
        Text("Pide en tu campus", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
        Spacer(Modifier.height(28.dp))

        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(if (modoRegistro) "Crear cuenta" else "Iniciar sesión", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                if (modoRegistro) {
                    OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
                OutlinedTextField(value = correo, onValueChange = { correo = it }, label = { Text("Correo") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Contraseña") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                if (error != null) Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                Button(
                    onClick = {
                        error = when {
                            modoRegistro && nombre.isBlank() -> "Ingresa tu nombre"
                            !correo.contains("@") -> "Ingresa un correo válido"
                            password.length < 4 -> "La contraseña debe tener al menos 4 caracteres"
                            modoRegistro -> onRegistro(nombre, correo, password)
                            else -> onLogin(correo, password)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TealMarca)
                ) { Text(if (modoRegistro) "Registrarme" else "Entrar") }
                TextButton(onClick = { modoRegistro = !modoRegistro; error = null }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    Text(if (modoRegistro) "¿Ya tienes cuenta? Inicia sesión" else "¿No tienes cuenta? Regístrate")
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
                Text("Hola, ${nombreUsuario.substringBefore(" ")}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
        }

        OutlinedTextField(
            value = busqueda, onValueChange = onBusqueda,
            placeholder = { Text("Buscar cafetería por nombre...") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true, shape = RoundedCornerShape(28.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White, unfocusedContainerColor = Color.White,
                focusedBorderColor = Color.Transparent, unfocusedBorderColor = Color.Transparent
            ),
            modifier = Modifier.fillMaxWidth()
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(selected = filtroAbierta, onClick = onToggleAbierta, label = { Text("Abierta") },
                    leadingIcon = if (filtroAbierta) { { Icon(Icons.Filled.Check, null, Modifier.size(16.dp)) } } else null)
            }
            item {
                FilterChip(selected = filtroCerrada, onClick = onToggleCerrada, label = { Text("Cerrada") },
                    leadingIcon = if (filtroCerrada) { { Icon(Icons.Filled.Check, null, Modifier.size(16.dp)) } } else null)
            }
            items(filtrosCategoria) { cat ->
                val selected = cat in categoriasSeleccionadas
                FilterChip(selected = selected, onClick = { onToggleCategoria(cat) }, label = { Text(cat) },
                    leadingIcon = if (selected) { { Icon(Icons.Filled.Check, null, Modifier.size(16.dp)) } } else null)
            }
        }

        Column {
            Text("Rango de precio: \$${rangoPrecio.start.toInt()} - \$${rangoPrecio.endInclusive.toInt()}", style = MaterialTheme.typography.labelLarge)
            RangeSlider(value = rangoPrecio, onValueChange = onRangoPrecio, valueRange = 0f..200f, steps = 19,
                colors = SliderDefaults.colors(thumbColor = TealMarca, activeTrackColor = TealMarca))
        }
    }
}

@Composable
private fun CafeteriaCard(cafeteria: Cafeteria, favorita: Boolean, onFavorito: () -> Unit, onVerMenu: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)) {
        Row(modifier = Modifier.padding(8.dp)) {
            FotoPlaceholder(color = Color(cafeteria.color), icono = Icons.Filled.Restaurant,
                modifier = Modifier.size(width = 96.dp, height = 118.dp).clip(RoundedCornerShape(12.dp)))
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(cafeteria.nombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    IconButton(onClick = onFavorito, modifier = Modifier.size(32.dp)) {
                        Icon(if (favorita) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder, contentDescription = "Favorito",
                            tint = if (favorita) Color(0xFFE53935) else Color.Gray)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Estrellas(cafeteria.calificacion)
                    Spacer(Modifier.width(4.dp))
                    Text("${"%.1f".format(cafeteria.calificacion)} (${cafeteria.resenas})", style = MaterialTheme.typography.bodySmall)
                }
                Row(verticalAlignment = Alignment.Top) {
                    Icon(Icons.Filled.Place, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(cafeteria.direccion, style = MaterialTheme.typography.bodySmall, maxLines = 2)
                }
                Text("\$${cafeteria.precioMin} - \$${cafeteria.precioMax}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(if (cafeteria.abierta) "Abierta" else "Cerrada",
                        color = if (cafeteria.abierta) VerdeAbierta else RojoCerrada, fontWeight = FontWeight.Medium)
                    Button(onClick = onVerMenu,
                        colors = ButtonDefaults.buttonColors(containerColor = BotonMenu, contentColor = Color.Black),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp), modifier = Modifier.height(36.dp)) {
                        Text("Ver menú")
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
                Text("\$${producto.precio}", style = MaterialTheme.typography.bodySmall, color = TealMarca, fontWeight = FontWeight.SemiBold)
                Estrellas(producto.calificacion, tamano = 14.dp)
                Text(nombreCafeteria, style = MaterialTheme.typography.labelSmall, maxLines = 1, color = Color.Gray)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PedidoSheet(cafeteria: Cafeteria, productos: List<Producto>, onConfirmar: (Pedido) -> Unit) {
    var productoSeleccionado by remember { mutableStateOf(productos.first()) }
    var cantidad by remember { mutableIntStateOf(1) }
    val opcionesEntrega = listOf("Recolección en sitio", "Entrega")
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
        Text("Pedido en ${cafeteria.nombre}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)

        // Selector de producto del menú real
        Text("Producto", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
        productos.forEach { p ->
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                RadioButton(selected = productoSeleccionado.id == p.id, onClick = { productoSeleccionado = p; if (cantidad > 10) cantidad = 10 })
                Column {
                    Text("${p.nombre}  -  \$${p.precio}", style = MaterialTheme.typography.bodyMedium)
                    Text(p.descripcion, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                }
            }
        }

        HorizontalDivider()
        // Req 3: Stepper
        Text("Cantidad", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
        Row(verticalAlignment = Alignment.CenterVertically) {
            FilledTonalIconButton(onClick = { if (cantidad > 1) cantidad-- }, enabled = cantidad > 1) {
                Icon(Icons.Filled.Remove, contentDescription = "Disminuir")
            }
            Text("$cantidad", modifier = Modifier.widthIn(min = 48.dp), style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            FilledTonalIconButton(onClick = { if (cantidad < 10) cantidad++ }, enabled = cantidad < 10) {
                Icon(Icons.Filled.Add, contentDescription = "Aumentar")
            }
            Spacer(Modifier.width(12.dp))
            Text("Total: \$${total}", style = MaterialTheme.typography.titleMedium, color = TealMarca, fontWeight = FontWeight.Bold)
        }

        HorizontalDivider()
        // Req 4: RadioButtons
        Text("Forma de entrega", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
        opcionesEntrega.forEach { opcion ->
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().heightIn(min = 40.dp)) {
                RadioButton(selected = entregaSeleccionada == opcion, onClick = { entregaSeleccionada = opcion })
                Spacer(Modifier.width(4.dp)); Text(opcion)
            }
        }

        HorizontalDivider()
        // Req 5: TimePicker
        Text("Hora estimada", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
        OutlinedButton(onClick = { mostrarTimePicker = true }) { Text("Hora: $horaTexto") }

        // Req 6: DatePicker
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Programar con anticipación", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
                Text("Elige una fecha para otro día", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
            Switch(checked = programar, onCheckedChange = { programar = it })
        }
        if (programar) { OutlinedButton(onClick = { mostrarDatePicker = true }) { Text("Fecha: $fechaTexto") } }

        HorizontalDivider()
        // Req 7: Dropdown pago
        Text("Método de pago", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
        ExposedDropdownMenuBox(expanded = pagoExpandido, onExpandedChange = { pagoExpandido = !pagoExpandido }) {
            OutlinedTextField(value = metodoPago, onValueChange = {}, readOnly = true, label = { Text("Selecciona método") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = pagoExpandido) },
                modifier = Modifier.menuAnchor().fillMaxWidth())
            ExposedDropdownMenu(expanded = pagoExpandido, onDismissRequest = { pagoExpandido = false }) {
                metodosPago.forEach { metodo ->
                    DropdownMenuItem(text = { Text(metodo) }, onClick = { metodoPago = metodo; pagoExpandido = false })
                }
            }
        }

        // Req 10: Confirmar y pagar
        Button(
            onClick = {
                val fechaFinal = if (programar && fechaSeleccionadaMillis != null) fechaTexto else "Hoy"
                onConfirmar(Pedido(
                    id = System.currentTimeMillis(),
                    cafeteria = cafeteria.nombre, producto = productoSeleccionado.nombre,
                    cantidad = cantidad, total = total, entrega = entregaSeleccionada,
                    hora = horaTexto, fecha = fechaFinal, metodoPago = metodoPago,
                    estado = EstadoPedido.RECIBIDO
                ))
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = TealMarca),
            enabled = !programar || fechaSeleccionadaMillis != null
        ) { Text("Confirmar y pagar  •  \$${total}", fontWeight = FontWeight.SemiBold) }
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
                Text("Aún no tienes pedidos.\nExplora cafeterías y haz tu primer pedido.", color = Color.Gray)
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
                            Text("${pedido.entrega} • ${pedido.hora} • ${pedido.fecha}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                            Text("Pago: ${pedido.metodoPago}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Total: \$${pedido.total}", color = TealMarca, fontWeight = FontWeight.Bold)
                                if (pedido.estado != EstadoPedido.ENTREGADO) {
                                    TextButton(onClick = { store.avanzarEstado(pedido.id) }) { Text("Actualizar estado") }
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
        EstadoPedido.RECIBIDO -> Color(0xFF1976D2)
        EstadoPedido.EN_PREPARACION -> Color(0xFFF57C00)
        EstadoPedido.LISTO -> VerdeAbierta
        EstadoPedido.ENTREGADO -> Color.Gray
    }
    Surface(color = color.copy(alpha = 0.12f), shape = RoundedCornerShape(50)) {
        Text(estado.etiqueta, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            color = color, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun FavoritosScreen(store: AppStore, onVerMenu: (Cafeteria) -> Unit) {
    val favs = SampleData.cafeterias.filter { it.id in store.favoritos }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Favoritos", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        if (favs.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No tienes cafeterías favoritas.\nMarca el corazón en Inicio.", color = Color.Gray)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(favs, key = { it.id }) { cafeteria ->
                    CafeteriaCard(cafeteria = cafeteria, favorita = true, onFavorito = { store.toggleFavorito(cafeteria.id) }, onVerMenu = { onVerMenu(cafeteria) })
                }
            }
        }
    }
}

@Composable
private fun PerfilScreen(store: AppStore, onToggleNotificaciones: (Boolean) -> Unit, onLogout: () -> Unit) {
    val usuario = store.usuario
    Column(modifier = Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Perfil", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(48.dp).clip(CircleShape).background(FondoHeader), contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.Person, contentDescription = null, tint = TealMarca)
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(usuario?.nombre ?: "", fontWeight = FontWeight.Medium)
                    Text(usuario?.correo ?: "", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                }
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Notificaciones del pedido", fontWeight = FontWeight.Medium)
                    Text(if (store.notificacionesActivas) "Recibirás avisos del estado" else "Notificaciones desactivadas",
                        style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                }
                // Req 9: Switch
                Switch(checked = store.notificacionesActivas, onCheckedChange = onToggleNotificaciones)
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Resumen", fontWeight = FontWeight.Medium)
                Text("Pedidos realizados: ${store.pedidos.size}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                Text("Favoritos: ${store.favoritos.size}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
        }

        Spacer(Modifier.weight(1f))
        OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) { Text("Cerrar sesión") }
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
    val items = listOf("Inicio" to Icons.Filled.Home, "Pedidos" to Icons.Outlined.Receipt, "Favoritos" to Icons.Outlined.FavoriteBorder, "Perfil" to Icons.Outlined.Person)
    NavigationBar(containerColor = Color.White) {
        items.forEachIndexed { index, (etiqueta, icono) ->
            NavigationBarItem(selected = tabActual == index, onClick = { onTab(index) },
                icon = { Icon(icono, contentDescription = etiqueta) }, label = { Text(etiqueta) },
                colors = NavigationBarItemDefaults.colors(indicatorColor = FondoHeader))
        }
    }
}

private fun formatDate(millis: Long): String {
    val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    sdf.timeZone = java.util.TimeZone.getTimeZone("UTC")
    return sdf.format(Date(millis))
}

