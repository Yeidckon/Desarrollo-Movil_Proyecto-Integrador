package com.example.unifood.ui.detalle

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.unifood.domain.Establecimiento
import com.example.unifood.domain.Producto
import com.example.unifood.domain.Resena
import com.example.unifood.ui.AppViewModelProvider
import com.example.unifood.ui.components.BotonFavorito
import com.example.unifood.ui.components.EstadoBadge
import com.example.unifood.ui.components.EstadoVacio
import com.example.unifood.ui.components.Estrellas
import com.example.unifood.ui.components.FotoPlaceholder
import com.example.unifood.ui.components.MapaOsm
import com.example.unifood.ui.components.abrirComoLlegar
import com.example.unifood.ui.theme.EstrellaColor
import com.example.unifood.ui.theme.RojoCerrada
import com.example.unifood.ui.theme.RojoCerradaFondo
import com.example.unifood.ui.theme.TealMarca
import com.example.unifood.ui.theme.TealOscuro
import com.example.unifood.ui.theme.TextoPrincipal
import com.example.unifood.ui.theme.TextoSecundario
import org.osmdroid.util.GeoPoint
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleScreen(
    onVolver: () -> Unit,
    onVerEnMapa: (Long) -> Unit,
    onPedidoCreado: () -> Unit,
    viewModel: DetalleViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val context = LocalContext.current
    var mostrarCarrito by rememberSaveable { mutableStateOf(false) }
    var mostrarCalificar by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.eventos.collect { e ->
            when (e) {
                is EventoDetalle.Mensaje -> snackbar.showSnackbar(e.texto)
                is EventoDetalle.PedidoCreado -> {
                    mostrarCarrito = false
                    snackbar.showSnackbar("Pedido #${e.id} confirmado. Te avisaremos cuando esté listo.")
                    onPedidoCreado()
                }
            }
        }
    }

    val est = state.establecimiento
    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = { Text(est?.nombre ?: "", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onVolver) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver") }
                },
                actions = {
                    if (est != null) BotonFavorito(est.esFavorito, { viewModel.alternarFavorito() }, tinteInactivo = Color.White)
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = TealOscuro,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        },
        bottomBar = {
            if (state.carrito.totalPiezas > 0) {
                Surface(shadowElevation = 12.dp, color = MaterialTheme.colorScheme.surface) {
                    Button(
                        onClick = { mostrarCarrito = true },
                        modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp).height(54.dp).testTag("boton_carrito"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(Icons.Filled.ShoppingCart, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Ver carrito (${state.carrito.totalPiezas})", fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        Text("\$${state.total}", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    ) { padding ->
        when {
            state.cargando -> Box(Modifier.fillMaxSize().padding(padding), Alignment.Center) { CircularProgressIndicator() }
            est == null -> EstadoVacio(Icons.Filled.Info, "Establecimiento no disponible", "Es posible que haya sido eliminado.", Modifier.padding(padding))
            else -> DetalleContenido(
                state = state,
                est = est,
                padding = padding,
                onAgregar = viewModel::agregar,
                onQuitar = viewModel::quitar,
                onCalificar = { mostrarCalificar = true },
                onVerEnMapa = { onVerEnMapa(est.id) },
                onComoLlegar = { abrirComoLlegar(context, est) }
            )
        }
    }

    if (mostrarCalificar && est != null) {
        CalificarDialog(
            inicial = est.miCalificacion ?: 0,
            nombre = est.nombre,
            onCerrar = { mostrarCalificar = false },
            onGuardar = { estrellas, comentario ->
                mostrarCalificar = false
                viewModel.calificar(estrellas, comentario)
            }
        )
    }

    if (mostrarCarrito && est != null) {
        ModalBottomSheet(
            onDismissRequest = { mostrarCarrito = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            CheckoutSheet(
                state = state,
                est = est,
                onAgregar = viewModel::agregar,
                onQuitar = viewModel::quitar,
                onConfirmar = viewModel::confirmarPedido
            )
        }
    }
}

@Composable
private fun DetalleContenido(
    state: DetalleUiState,
    est: Establecimiento,
    padding: PaddingValues,
    onAgregar: (Long) -> Unit,
    onQuitar: (Long) -> Unit,
    onCalificar: () -> Unit,
    onVerEnMapa: () -> Unit,
    onComoLlegar: () -> Unit
) {
    LazyColumn(
        Modifier.fillMaxSize().padding(padding).testTag("detalle_lista"),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            FotoPlaceholder(Color(est.colorArgb), Icons.Filled.Restaurant, Modifier.fillMaxWidth().height(150.dp), 56.dp)
        }
        item {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(est.nombre, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    EstadoBadge(est.abierta)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Estrellas(est.calificacion, 18.dp)
                    Spacer(Modifier.width(6.dp))
                    Text(if (est.resenas == 0) "Sin reseñas todavía" else "${"%.1f".format(est.calificacion)} · ${est.resenas} reseñas", style = MaterialTheme.typography.bodyMedium)
                }
                Text(est.descripcion, style = MaterialTheme.typography.bodyMedium, color = TextoSecundario)
                Fila(Icons.Filled.Place, est.direccion)
                Fila(Icons.Filled.Schedule, "Horario: ${est.horarioTexto}  ·  \$${est.precioMin}–\$${est.precioMax}")
                if (est.registradoPor != null) Fila(Icons.Filled.Info, "Registrado por ${est.registradoPor}")
            }
        }
        if (!est.abierta) {
            item {
                Surface(color = RojoCerradaFondo, shape = RoundedCornerShape(12.dp), modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(
                        "Ahora está cerrada. Puedes armar tu pedido y programarlo para otro día.",
                        color = RojoCerrada, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        // Ubicación
        item {
            Seccion("Ubicación")
            Card(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                MapaOsm(
                    establecimientos = listOf(est),
                    centro = GeoPoint(est.latitud, est.longitud),
                    zoom = 17.5,
                    interactivo = false,
                    modifier = Modifier.fillMaxWidth().height(170.dp).testTag("mini_mapa")
                )
                Row(Modifier.padding(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onVerEnMapa, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.Map, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text("Ver en mapa")
                    }
                    Button(onClick = onComoLlegar, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.Directions, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text("Cómo llegar")
                    }
                }
            }
        }

        // Calificación del usuario
        item {
            Seccion("Tu calificación")
            Card(
                onClick = onCalificar,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        if (est.miCalificacion != null) {
                            Estrellas(est.miCalificacion.toDouble(), 22.dp)
                            Text("Toca para editar tu reseña", style = MaterialTheme.typography.bodySmall, color = TealOscuro)
                        } else {
                            Text("¿Ya comiste aquí?", fontWeight = FontWeight.SemiBold, color = TealOscuro)
                            Text("Califica el lugar y ayuda a otros estudiantes", style = MaterialTheme.typography.bodySmall, color = TealOscuro)
                        }
                    }
                    Button(onClick = onCalificar, modifier = Modifier.testTag("boton_calificar")) {
                        Icon(Icons.Filled.Star, null, Modifier.size(18.dp)); Spacer(Modifier.width(4.dp))
                        Text(if (est.miCalificacion != null) "Editar" else "Calificar")
                    }
                }
            }
        }

        // Menú
        item { Seccion("Menú") }
        if (state.menu.isEmpty()) {
            item {
                EstadoVacio(Icons.Filled.MenuBook, "Menú no disponible", "Este establecimiento aún no publica su menú.", Modifier.height(220.dp))
            }
        }
        state.menu.groupBy { it.categoria }.forEach { (categoria, productos) ->
            item(key = "cat_$categoria") {
                Text(
                    categoria, style = MaterialTheme.typography.labelLarge, color = TealMarca, fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 4.dp)
                )
            }
            items(productos, key = { it.id }) { p ->
                ProductoFila(p, state.carrito.cantidad(p.id), { onAgregar(p.id) }, { onQuitar(p.id) })
            }
        }

        // Reseñas
        item { Seccion("Reseñas de la comunidad") }
        if (state.resenas.isEmpty()) {
            item {
                Text(
                    "Aún no hay reseñas escritas. ¡Sé el primero!",
                    color = TextoSecundario, modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
        items(state.resenas, key = { "r_${it.usuarioNombre}_${it.fecha}" }) { r -> ResenaFila(r) }
    }
}

@Composable
private fun Seccion(titulo: String) {
    Text(
        titulo, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 8.dp)
    )
}

@Composable
private fun Fila(icono: androidx.compose.ui.graphics.vector.ImageVector, texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icono, null, Modifier.size(16.dp), tint = TextoSecundario)
        Spacer(Modifier.width(6.dp))
        Text(texto, style = MaterialTheme.typography.bodyMedium, color = TextoPrincipal)
    }
}

@Composable
private fun ProductoFila(p: Producto, cantidad: Int, onAgregar: () -> Unit, onQuitar: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp).testTag("producto_${p.nombre}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FotoPlaceholder(Color(p.colorArgb), Icons.Filled.Fastfood, Modifier.size(60.dp).clip(RoundedCornerShape(12.dp)), 26.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(p.nombre, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(p.descripcion, style = MaterialTheme.typography.bodySmall, color = TextoSecundario, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text("\$${p.precio}", color = TealMarca, fontWeight = FontWeight.Bold)
        }
        if (cantidad == 0) {
            FilledIconButton(onClick = onAgregar) { Icon(Icons.Filled.Add, "Agregar ${p.nombre}") }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                FilledTonalIconButton(onClick = onQuitar, modifier = Modifier.size(36.dp)) { Icon(Icons.Filled.Remove, "Quitar ${p.nombre}") }
                Text("$cantidad", fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.widthIn(min = 28.dp))
                FilledIconButton(onClick = onAgregar, modifier = Modifier.size(36.dp)) { Icon(Icons.Filled.Add, "Agregar ${p.nombre}") }
            }
        }
    }
}

@Composable
private fun ResenaFila(r: Resena) {
    val fecha = remember(r.fecha) { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(r.fecha)) }
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Box(Modifier.size(36.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer), Alignment.Center) {
            Text(r.usuarioNombre.take(1).uppercase(), color = TealOscuro, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(10.dp))
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(r.usuarioNombre, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.width(8.dp))
                Text(fecha, style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
            }
            Estrellas(r.estrellas.toDouble(), 14.dp)
            if (r.comentario.isNotBlank()) Text(r.comentario, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun CalificarDialog(inicial: Int, nombre: String, onCerrar: () -> Unit, onGuardar: (Int, String) -> Unit) {
    var estrellas by rememberSaveable { mutableIntStateOf(inicial) }
    var comentario by rememberSaveable { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text("Calificar $nombre") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    for (i in 1..5) {
                        Icon(
                            if (i <= estrellas) Icons.Filled.Star else Icons.Filled.StarBorder,
                            contentDescription = "$i estrellas",
                            tint = EstrellaColor,
                            modifier = Modifier.size(44.dp).clickable { estrellas = i }.testTag("estrella_$i")
                        )
                    }
                }
                Text(
                    when (estrellas) { 0 -> "Toca una estrella"; 1 -> "Malo"; 2 -> "Regular"; 3 -> "Bueno"; 4 -> "Muy bueno"; else -> "Excelente" },
                    modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center, fontWeight = FontWeight.SemiBold
                )
                OutlinedTextField(
                    value = comentario,
                    onValueChange = { if (it.length <= 280) comentario = it },
                    label = { Text("Comentario (opcional)") },
                    supportingText = { Text("${comentario.length}/280") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onGuardar(estrellas, comentario) }, enabled = estrellas > 0, modifier = Modifier.testTag("guardar_calificacion")) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onCerrar) { Text("Cancelar") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CheckoutSheet(
    state: DetalleUiState,
    est: Establecimiento,
    onAgregar: (Long) -> Unit,
    onQuitar: (Long) -> Unit,
    onConfirmar: (entrega: String, hora: String, fecha: String?, pago: String) -> Unit
) {
    val opcionesEntrega = listOf("Recolección en sitio", "Entrega en mi edificio")
    var entrega by rememberSaveable { mutableStateOf(opcionesEntrega[0]) }
    var mostrarHora by rememberSaveable { mutableStateOf(false) }
    val ahora = remember { Calendar.getInstance() }
    val horaState = rememberTimePickerState(
        initialHour = (ahora.get(Calendar.HOUR_OF_DAY) + 1) % 24, initialMinute = 0, is24Hour = true
    )
    var programar by rememberSaveable { mutableStateOf(!est.abierta) }
    var mostrarFecha by rememberSaveable { mutableStateOf(false) }
    var fechaMillis by rememberSaveable { mutableStateOf<Long?>(null) }
    val hoyUtc = remember {
        Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
    // Solo se permiten fechas futuras (validación en la propia UI)
    val fechaState = rememberDatePickerState(
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis > hoyUtc
        }
    )
    val metodosPago = listOf("Tarjeta guardada", "Efectivo al recoger", "Transferencia")
    var pago by rememberSaveable { mutableStateOf(metodosPago[0]) }
    var pagoAbierto by remember { mutableStateOf(false) }

    val horaTexto = "%02d:%02d".format(horaState.hour, horaState.minute)
    val fechaTexto = fechaMillis?.let {
        SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).apply { timeZone = TimeZone.getTimeZone("UTC") }.format(Date(it))
    }
    val puedeConfirmar = (!programar || fechaMillis != null) && state.carrito.totalPiezas > 0 && !state.enviando

    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Tu pedido en ${est.nombre}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        state.menu.filter { state.carrito.cantidad(it.id) > 0 }.forEach { p ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(p.nombre, modifier = Modifier.weight(1f))
                FilledTonalIconButton(onClick = { onQuitar(p.id) }, modifier = Modifier.size(32.dp)) { Icon(Icons.Filled.Remove, "Quitar") }
                Text("${state.carrito.cantidad(p.id)}", modifier = Modifier.widthIn(min = 28.dp), textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
                FilledTonalIconButton(onClick = { onAgregar(p.id) }, modifier = Modifier.size(32.dp)) { Icon(Icons.Filled.Add, "Agregar") }
                Text("\$${p.precio * state.carrito.cantidad(p.id)}", modifier = Modifier.widthIn(min = 56.dp), textAlign = TextAlign.End, fontWeight = FontWeight.SemiBold)
            }
        }
        HorizontalDivider()

        Text("Forma de entrega", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        opcionesEntrega.forEach { opcion ->
            Row(
                Modifier.fillMaxWidth().heightIn(min = 44.dp).clip(RoundedCornerShape(12.dp)).clickable { entrega = opcion },
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(selected = entrega == opcion, onClick = { entrega = opcion })
                Text(opcion)
            }
        }
        HorizontalDivider()

        Text("Hora estimada", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        OutlinedButton(onClick = { mostrarHora = true }) { Icon(Icons.Filled.Schedule, null); Spacer(Modifier.width(6.dp)); Text("Hora: $horaTexto") }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Programar para otro día", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    if (est.abierta) "Elige una fecha futura" else "Obligatorio: el establecimiento está cerrado",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (est.abierta) TextoSecundario else RojoCerrada
                )
            }
            Switch(checked = programar, onCheckedChange = { if (est.abierta) programar = it }, enabled = est.abierta)
        }
        if (programar) {
            OutlinedButton(onClick = { mostrarFecha = true }) { Text("Fecha: ${fechaTexto ?: "Seleccionar"}") }
        }
        HorizontalDivider()

        Text("Método de pago", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        ExposedDropdownMenuBox(expanded = pagoAbierto, onExpandedChange = { pagoAbierto = it }) {
            OutlinedTextField(
                value = pago, onValueChange = {}, readOnly = true,
                label = { Text("Selecciona método") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = pagoAbierto) },
                modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth()
            )
            ExposedDropdownMenu(expanded = pagoAbierto, onDismissRequest = { pagoAbierto = false }) {
                metodosPago.forEach { m -> DropdownMenuItem(text = { Text(m) }, onClick = { pago = m; pagoAbierto = false }) }
            }
        }

        Button(
            onClick = { onConfirmar(entrega, horaTexto, if (programar) fechaTexto else null, pago) },
            enabled = puedeConfirmar,
            modifier = Modifier.fillMaxWidth().height(54.dp).testTag("confirmar_pedido"),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = TealMarca, disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            if (state.enviando) CircularProgressIndicator(Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
            else Text("Confirmar y pagar  ·  \$${state.total}", fontWeight = FontWeight.Bold)
        }
        if (programar && fechaMillis == null) {
            Text("Selecciona una fecha para confirmar.", color = RojoCerrada, style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.height(24.dp))
    }

    if (mostrarHora) {
        AlertDialog(
            onDismissRequest = { mostrarHora = false },
            confirmButton = { TextButton(onClick = { mostrarHora = false }) { Text("OK") } },
            text = { TimePicker(state = horaState) }
        )
    }
    if (mostrarFecha) {
        DatePickerDialog(
            onDismissRequest = { mostrarFecha = false },
            confirmButton = {
                TextButton(onClick = { fechaMillis = fechaState.selectedDateMillis; mostrarFecha = false }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { mostrarFecha = false }) { Text("Cancelar") } }
        ) { DatePicker(state = fechaState) }
    }
}

