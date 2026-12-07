package com.example.unifood

import android.widget.Toast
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

data class Cafeteria(
    val nombre: String,
    val calificacion: Double,
    val resenas: Int,
    val direccion: String,
    val abierta: Boolean,
    val categorias: List<String>,
    val precioMin: Int,
    val precioMax: Int,
    val color: Color
)

data class Producto(
    val nombre: String,
    val precio: Int,
    val calificacion: Double,
    val etiqueta: String,
    val color: Color
)

private val cafeterias = listOf(
    Cafeteria("Cafetería de Ingeniería", 4.5, 18, "Edificio de Ingeniería, Campus", true, listOf("Desayuno", "Comida Mexicana"), 35, 120, Color(0xFF8D6E63)),
    Cafeteria("Cafetería de Ciencias", 4.5, 18, "Edificio de Ciencias, Campus", true, listOf("Desayuno", "Bebidas"), 25, 90, Color(0xFF6D8B74)),
    Cafeteria("Cafetería Central", 4.0, 31, "Plaza central, Campus", false, listOf("Comida Mexicana", "Bebidas"), 40, 150, Color(0xFF7986CB)),
    Cafeteria("Snack Derecho", 4.2, 12, "Facultad de Derecho, Campus", true, listOf("Desayuno", "Comida Mexicana"), 30, 85, Color(0xFFBCAAA4))
)

private val productos = listOf(
    Producto("Torta Cubana", 85, 4.0, "Más pedido en Ingeniería", Color(0xFFE57373)),
    Producto("Ensalada César", 70, 4.0, "Por precio", Color(0xFF81C784)),
    Producto("Café Americano", 25, 4.5, "Más pedido en Ciencias", Color(0xFFA1887F)),
    Producto("Burrito de Machaca", 55, 5.0, "Favorito de la semana", Color(0xFFFFB74D))
)

private val filtrosCategoria = listOf("Desayuno", "Comida Mexicana", "Bebidas")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen() {
    val context = LocalContext.current
    var busqueda by remember { mutableStateOf("") }
    var filtroAbierta by remember { mutableStateOf(false) }
    var filtroCerrada by remember { mutableStateOf(false) }
    var categoriasSeleccionadas by remember { mutableStateOf(setOf<String>()) }
    var rangoPrecio by remember { mutableStateOf(20f..160f) }
    var tabActual by remember { mutableIntStateOf(0) }
    var notificacionesActivas by remember { mutableStateOf(true) }

    var cafeteriaSeleccionada by remember { mutableStateOf<Cafeteria?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val filtradas = cafeterias.filter { c ->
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

    Scaffold(
        containerColor = FondoPantalla,
        contentWindowInsets = WindowInsets(0.dp),
        bottomBar = { BarraInferior(tabActual) { tabActual = it } }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            Encabezado(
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

            when (tabActual) {
                0 -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Text(
                                "${filtradas.size} cafetería(s) encontrada(s)",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.Gray
                            )
                        }
                        items(filtradas, key = { it.nombre }) { cafeteria ->
                            CafeteriaCard(cafeteria) { cafeteriaSeleccionada = cafeteria }
                        }
                        if (filtradas.isEmpty()) {
                            item {
                                Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                                    Text("No hay cafeterías con esos filtros")
                                }
                            }
                        }
                        item {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Recomendaciones inteligentes", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Medium)
                            Text("Productos más pedidos", style = MaterialTheme.typography.bodyMedium)
                        }
                        item {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                items(productos) { producto -> ProductoCard(producto) }
                            }
                        }
                    }
                }
                1 -> PantallaPlaceholder("Tus pedidos aparecerán aquí")
                2 -> PantallaPlaceholder("Tus favoritos aparecerán aquí")
                3 -> PerfilScreen(notificacionesActivas = notificacionesActivas, onToggleNotificaciones = { notificacionesActivas = it })
            }
        }
    }

    if (cafeteriaSeleccionada != null) {
        ModalBottomSheet(
            onDismissRequest = { cafeteriaSeleccionada = null },
            sheetState = sheetState,
            containerColor = Color.White
        ) {
            PedidoSheet(
                cafeteria = cafeteriaSeleccionada!!,
                onConfirmar = { resumen ->
                    cafeteriaSeleccionada = null
                    Toast.makeText(context, resumen, Toast.LENGTH_LONG).show()
                }
            )
        }
    }
}

@Composable
private fun Encabezado(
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
        modifier = Modifier
            .fillMaxWidth()
            .background(FondoHeader)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(40.dp).clip(CircleShape).background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Restaurant, contentDescription = null, tint = TealMarca)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = TealMarca, fontWeight = FontWeight.Bold)) { append("Uni") }
                    withStyle(SpanStyle(color = DoradoMarca, fontWeight = FontWeight.Bold)) { append("Food") }
                },
                fontSize = 28.sp
            )
        }

        OutlinedTextField(
            value = busqueda,
            onValueChange = onBusqueda,
            placeholder = { Text("Buscar cafetería por nombre...") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(28.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent
            ),
            modifier = Modifier.fillMaxWidth()
        )

        // Req 2: FilterChips estado + categoría (selección múltiple no excluyente)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = filtroAbierta,
                    onClick = onToggleAbierta,
                    label = { Text("Abierta") },
                    leadingIcon = if (filtroAbierta) { { Icon(Icons.Filled.Check, null, modifier = Modifier.size(16.dp)) } } else null
                )
            }
            item {
                FilterChip(
                    selected = filtroCerrada,
                    onClick = onToggleCerrada,
                    label = { Text("Cerrada") },
                    leadingIcon = if (filtroCerrada) { { Icon(Icons.Filled.Check, null, modifier = Modifier.size(16.dp)) } } else null
                )
            }
            items(filtrosCategoria) { cat ->
                val selected = cat in categoriasSeleccionadas
                FilterChip(
                    selected = selected,
                    onClick = { onToggleCategoria(cat) },
                    label = { Text(cat) },
                    leadingIcon = if (selected) { { Icon(Icons.Filled.Check, null, modifier = Modifier.size(16.dp)) } } else null
                )
            }
        }

        // Req 8: RangeSlider para rango de precio
        Column {
            Text(
                "Rango de precio: \$${rangoPrecio.start.toInt()} - \$${rangoPrecio.endInclusive.toInt()}",
                style = MaterialTheme.typography.labelLarge
            )
            RangeSlider(
                value = rangoPrecio,
                onValueChange = onRangoPrecio,
                valueRange = 0f..200f,
                steps = 19,
                colors = SliderDefaults.colors(thumbColor = TealMarca, activeTrackColor = TealMarca)
            )
        }
    }
}

@Composable
private fun CafeteriaCard(cafeteria: Cafeteria, onVerMenu: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(modifier = Modifier.padding(8.dp)) {
            FotoPlaceholder(
                color = cafeteria.color,
                icono = Icons.Filled.Restaurant,
                modifier = Modifier.size(width = 96.dp, height = 118.dp).clip(RoundedCornerShape(12.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(cafeteria.nombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Estrellas(cafeteria.calificacion)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("${"%.1f".format(cafeteria.calificacion)} (${cafeteria.resenas})", style = MaterialTheme.typography.bodySmall)
                }
                Row(verticalAlignment = Alignment.Top) {
                    Icon(Icons.Filled.Place, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(cafeteria.direccion, style = MaterialTheme.typography.bodySmall, maxLines = 2)
                }
                Text("\$${cafeteria.precioMin} - \$${cafeteria.precioMax}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (cafeteria.abierta) "Abierta" else "Cerrada",
                        color = if (cafeteria.abierta) VerdeAbierta else RojoCerrada,
                        fontWeight = FontWeight.Medium
                    )
                    Button(
                        onClick = onVerMenu,
                        colors = ButtonDefaults.buttonColors(containerColor = BotonMenu, contentColor = Color.Black),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Text("Ver menú")
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductoCard(producto: Producto) {
    Card(
        modifier = Modifier.width(150.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column {
            FotoPlaceholder(
                color = producto.color,
                icono = Icons.Filled.Fastfood,
                modifier = Modifier.fillMaxWidth().height(90.dp)
            )
            Column(modifier = Modifier.padding(8.dp)) {
                Text(producto.nombre, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1)
                Text("\$${producto.precio}", style = MaterialTheme.typography.bodySmall, color = TealMarca, fontWeight = FontWeight.SemiBold)
                Estrellas(producto.calificacion, tamano = 14.dp)
                Text(producto.etiqueta, style = MaterialTheme.typography.labelSmall, maxLines = 1)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PedidoSheet(cafeteria: Cafeteria, onConfirmar: (String) -> Unit) {
    // Req 3: cantidad con stepper
    var cantidad by remember { mutableIntStateOf(1) }
    // Req 4: forma de entrega (RadioButtons)
    val opcionesEntrega = listOf("Recolección en sitio", "Entrega")
    var entregaSeleccionada by remember { mutableStateOf(opcionesEntrega[0]) }
    // Req 5: hora (TimePicker)
    var mostrarTimePicker by remember { mutableStateOf(false) }
    val timePickerState = rememberTimePickerState(initialHour = 13, initialMinute = 30, is24Hour = true)
    // Req 6: fecha (DatePicker)
    var programar by remember { mutableStateOf(false) }
    var mostrarDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = System.currentTimeMillis() + 86_400_000L)
    var fechaSeleccionadaMillis by remember { mutableStateOf<Long?>(null) }
    // Req 7: método de pago (ExposedDropdownMenu)
    val metodosPago = listOf("Tarjeta guardada", "Efectivo", "Transferencia")
    var metodoPago by remember { mutableStateOf(metodosPago[0]) }
    var pagoExpandido by remember { mutableStateOf(false) }

    val producto = productos.first()
    val total = producto.precio * cantidad
    val horaTexto = "%02d:%02d".format(timePickerState.hour, timePickerState.minute)
    val fechaTexto = fechaSeleccionadaMillis?.let { formatDate(it) } ?: "Seleccionar fecha"

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Pedido en ${cafeteria.nombre}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Text("Producto: ${producto.nombre}  •  \$${producto.precio} c/u", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)

        // Req 3: Stepper
        Text("Cantidad", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
        Row(verticalAlignment = Alignment.CenterVertically) {
            FilledTonalIconButton(onClick = { if (cantidad > 1) cantidad-- }, enabled = cantidad > 1) {
                Icon(Icons.Filled.Remove, contentDescription = "Disminuir")
            }
            Text(
                "$cantidad",
                modifier = Modifier.widthIn(min = 48.dp),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            FilledTonalIconButton(onClick = { if (cantidad < 10) cantidad++ }, enabled = cantidad < 10) {
                Icon(Icons.Filled.Add, contentDescription = "Aumentar")
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text("Total: \$${total}", style = MaterialTheme.typography.titleMedium, color = TealMarca, fontWeight = FontWeight.Bold)
        }

        HorizontalDivider()

        // Req 4: RadioButtons forma de entrega
        Text("Forma de entrega", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
        opcionesEntrega.forEach { opcion ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().heightIn(min = 40.dp)
            ) {
                RadioButton(selected = entregaSeleccionada == opcion, onClick = { entregaSeleccionada = opcion })
                Spacer(modifier = Modifier.width(4.dp))
                Text(opcion)
            }
        }

        HorizontalDivider()

        // Req 5: TimePicker
        Text("Hora estimada", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
        OutlinedButton(onClick = { mostrarTimePicker = true }) {
            Text("Hora: $horaTexto")
        }

        // Req 6: DatePicker (programar con anticipación)
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Programar con anticipación", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
                Text("Elige una fecha para otro día", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
            Switch(checked = programar, onCheckedChange = { programar = it })
        }
        if (programar) {
            OutlinedButton(onClick = { mostrarDatePicker = true }) {
                Text("Fecha: $fechaTexto")
            }
        }

        HorizontalDivider()

        // Req 7: ExposedDropdownMenu método de pago
        Text("Método de pago", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
        ExposedDropdownMenuBox(expanded = pagoExpandido, onExpandedChange = { pagoExpandido = !pagoExpandido }) {
            OutlinedTextField(
                value = metodoPago,
                onValueChange = {},
                readOnly = true,
                label = { Text("Selecciona método") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = pagoExpandido) },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(expanded = pagoExpandido, onDismissRequest = { pagoExpandido = false }) {
                metodosPago.forEach { metodo ->
                    DropdownMenuItem(
                        text = { Text(metodo) },
                        onClick = { metodoPago = metodo; pagoExpandido = false }
                    )
                }
            }
        }

        // Req 10: Botón confirmar y pagar (acción destacada)
        Button(
            onClick = {
                val fechaParte = if (programar && fechaSeleccionadaMillis != null) " el $fechaTexto" else ""
                onConfirmar("Pedido confirmado: $cantidad x ${producto.nombre} ($entregaSeleccionada, $horaTexto$fechaParte). Pago: $metodoPago. Total \$${total}")
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = TealMarca),
            enabled = !programar || fechaSeleccionadaMillis != null
        ) {
            Text("Confirmar y pagar  •  \$${total}", fontWeight = FontWeight.SemiBold)
        }
        Spacer(modifier = Modifier.height(16.dp))
    }

    // TimePicker dialog
    if (mostrarTimePicker) {
        AlertDialog(
            onDismissRequest = { mostrarTimePicker = false },
            confirmButton = { TextButton(onClick = { mostrarTimePicker = false }) { Text("OK") } },
            dismissButton = { TextButton(onClick = { mostrarTimePicker = false }) { Text("Cancelar") } },
            text = { TimePicker(state = timePickerState) }
        )
    }

    // DatePicker dialog
    if (mostrarDatePicker) {
        DatePickerDialog(
            onDismissRequest = { mostrarDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    fechaSeleccionadaMillis = datePickerState.selectedDateMillis
                    mostrarDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { mostrarDatePicker = false }) { Text("Cancelar") } }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun PerfilScreen(notificacionesActivas: Boolean, onToggleNotificaciones: (Boolean) -> Unit) {
    // Req 9: Switch para notificaciones
    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Perfil", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(48.dp).clip(CircleShape).background(FondoHeader),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.Person, contentDescription = null, tint = TealMarca)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Estudiante UAS", fontWeight = FontWeight.Medium)
                    Text("Cuenta de demostración", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                }
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Notificaciones del pedido", fontWeight = FontWeight.Medium)
                    Text(
                        if (notificacionesActivas) "Recibirás avisos del estado" else "Notificaciones desactivadas",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
                Switch(checked = notificacionesActivas, onCheckedChange = onToggleNotificaciones)
            }
        }
    }
}

@Composable
private fun PantallaPlaceholder(mensaje: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(mensaje, style = MaterialTheme.typography.bodyLarge, color = Color.Gray)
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
    Box(
        modifier = modifier.background(Brush.linearGradient(listOf(color, color.copy(alpha = 0.6f)))),
        contentAlignment = Alignment.Center
    ) {
        Icon(icono, contentDescription = null, tint = Color.White.copy(alpha = 0.9f), modifier = Modifier.size(32.dp))
    }
}

@Composable
private fun BarraInferior(tabActual: Int, onTab: (Int) -> Unit) {
    val items = listOf(
        "Inicio" to Icons.Filled.Home,
        "Pedidos" to Icons.Outlined.Receipt,
        "Favoritos" to Icons.Outlined.FavoriteBorder,
        "Perfil" to Icons.Outlined.Person
    )
    NavigationBar(containerColor = Color.White) {
        items.forEachIndexed { index, (etiqueta, icono) ->
            NavigationBarItem(
                selected = tabActual == index,
                onClick = { onTab(index) },
                icon = { Icon(icono, contentDescription = etiqueta) },
                label = { Text(etiqueta) },
                colors = NavigationBarItemDefaults.colors(indicatorColor = FondoHeader)
            )
        }
    }
}

private fun formatDate(millis: Long): String {
    val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    return sdf.format(Date(millis))
}


