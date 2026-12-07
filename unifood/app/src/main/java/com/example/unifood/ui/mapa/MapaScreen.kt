package com.example.unifood.ui.mapa

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.unifood.domain.CATEGORIAS
import com.example.unifood.domain.Establecimiento
import com.example.unifood.ui.AppViewModelProvider
import com.example.unifood.ui.components.ControladorMapa
import com.example.unifood.ui.components.EstadoBadge
import com.example.unifood.ui.components.Estrellas
import com.example.unifood.ui.components.MapaOsm
import com.example.unifood.ui.components.abrirComoLlegar
import com.example.unifood.ui.theme.DoradoMarca
import com.example.unifood.ui.theme.RojoCerrada
import com.example.unifood.ui.theme.TealMarca
import com.example.unifood.ui.theme.TealOscuro
import com.example.unifood.ui.theme.TextoPrincipal
import com.example.unifood.ui.theme.TextoSecundario
import com.example.unifood.ui.theme.VerdeAbierta

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapaScreen(
    focoId: Long?,
    snackbar: SnackbarHostState,
    onAbrirEstablecimiento: (Long) -> Unit,
    viewModel: MapaViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val controlador = remember { ControladorMapa() }
    var modoRegistro by rememberSaveable { mutableStateOf(false) }
    var formularioAbierto by rememberSaveable { mutableStateOf(false) }
    var puntoRegistro by remember { mutableStateOf<Pair<Double, Double>?>(null) }
    var focoAplicado by rememberSaveable { mutableStateOf(false) }

    fun tienePermiso() = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED || ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED
    var permisoUbicacion by remember { mutableStateOf(tienePermiso()) }
    val lanzadorPermiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { r ->
        permisoUbicacion = r.values.any { it }
    }

    LaunchedEffect(Unit) { viewModel.mensajes.collect { snackbar.showSnackbar(it) } }

    // Si se llega desde el detalle, se centra y selecciona ese establecimiento una sola vez.
    LaunchedEffect(focoId, state.establecimientos) {
        if (!focoAplicado && focoId != null) {
            state.establecimientos.firstOrNull { it.id == focoId }?.let {
                viewModel.seleccionar(it.id)
                controlador.irA(it.latitud, it.longitud)
                focoAplicado = true
            }
        }
    }

    Box(Modifier.fillMaxSize()) {
        MapaOsm(
            establecimientos = state.establecimientos,
            modifier = Modifier.fillMaxSize().testTag("mapa"),
            mostrarMiUbicacion = permisoUbicacion,
            controlador = controlador,
            onSeleccionar = { viewModel.seleccionar(it.id) }
        )

        Column(Modifier.fillMaxWidth()) {
        // Franja bajo la barra de estado para que los íconos sigan siendo legibles sobre el mapa
        Spacer(Modifier.fillMaxWidth().windowInsetsTopHeight(WindowInsets.statusBars).background(TealOscuro))
        // Tarjeta superior: contador en vivo
        Card(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = TealOscuro),
            elevation = CardDefaults.cardElevation(6.dp)
        ) {
            Row(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                PuntoEnVivo()
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("Mapa en tiempo real", color = Color.White, fontWeight = FontWeight.Bold)
                    Text(
                        "${state.establecimientos.size} registrados · ${state.abiertos} abiertos ahora",
                        color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.testTag("contador_mapa")
                    )
                }
            }
        }
        // Accesos rápidos a cada establecimiento (debajo de la tarjeta, sin tapar los botones)
        if (!modoRegistro && state.establecimientos.isNotEmpty()) {
            LazyRow(
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.establecimientos, key = { it.id }) { e ->
                    Surface(
                        onClick = { viewModel.seleccionar(e.id); controlador.irA(e.latitud, e.longitud) },
                        shape = RoundedCornerShape(50),
                        color = if (state.seleccionado?.id == e.id) DoradoMarca else Color.White,
                        shadowElevation = 4.dp
                    ) {
                        Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(8.dp).clip(CircleShape).background(if (e.abierta) VerdeAbierta else RojoCerrada))
                            Spacer(Modifier.width(6.dp))
                            Text(e.nombre, style = MaterialTheme.typography.labelLarge, color = TextoPrincipal)
                        }
                    }
                }
            }
        }
        }

        if (modoRegistro) {
            // Mira central: la ubicación del nuevo establecimiento es el centro del mapa
            Icon(
                Icons.Filled.Place, contentDescription = "Ubicación del nuevo establecimiento",
                tint = DoradoMarca, modifier = Modifier.align(Alignment.Center).offset(y = (-22).dp).size(48.dp)
            )
        }

        Column(
            Modifier.align(Alignment.BottomEnd).padding(16.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!modoRegistro) {
                SmallFloatingActionButton(
                    onClick = {
                        if (!permisoUbicacion) {
                            lanzadorPermiso.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                        } else if (!controlador.irAMiUbicacion()) {
                            controlador.irA(25.8139, -108.9797, 17.0)
                        }
                    },
                    containerColor = Color.White, contentColor = TealMarca
                ) { Icon(Icons.Filled.MyLocation, "Mi ubicación") }

                if (state.seleccionado == null) {
                    ExtendedFloatingActionButton(
                        onClick = { modoRegistro = true },
                        icon = { Icon(Icons.Filled.AddLocationAlt, null) },
                        text = { Text("Registrar establecimiento") },
                        containerColor = DoradoMarca, contentColor = TextoPrincipal,
                        modifier = Modifier.testTag("fab_registrar")
                    )
                }
            }
        }

        if (modoRegistro) {
            Card(
                Modifier.align(Alignment.BottomCenter).padding(12.dp).fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Ubica el nuevo establecimiento", fontWeight = FontWeight.Bold)
                    Text("Mueve el mapa hasta que el marcador dorado quede sobre el lugar.", color = TextoSecundario, style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { modoRegistro = false }, modifier = Modifier.weight(1f)) { Text("Cancelar") }
                        Button(
                            onClick = {
                                val c = controlador.centro()
                                puntoRegistro = c.latitude to c.longitude
                                formularioAbierto = true
                            },
                            modifier = Modifier.weight(1f)
                        ) { Icon(Icons.Filled.Check, null); Spacer(Modifier.width(4.dp)); Text("Aquí") }
                    }
                }
            }
        } else {
            state.seleccionado?.let { est ->
                TarjetaSeleccionado(
                    est = est,
                    nuevo = est.id == state.ultimoRegistradoId,
                    onCerrar = { viewModel.seleccionar(null) },
                    onVerMenu = { onAbrirEstablecimiento(est.id) },
                    onComoLlegar = { abrirComoLlegar(context, est) },
                    modifier = Modifier.align(Alignment.BottomStart).padding(start = 12.dp, end = 12.dp, bottom = 12.dp)
                )
            }
        }
    }

    if (formularioAbierto) {
        ModalBottomSheet(
            onDismissRequest = { formularioAbierto = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            FormularioRegistro(
                onGuardar = { formulario ->
                    val (lat, lon) = puntoRegistro ?: return@FormularioRegistro
                    viewModel.registrar(formulario, lat, lon) { ok ->
                        if (ok) {
                            formularioAbierto = false
                            modoRegistro = false
                            controlador.irA(lat, lon)
                        }
                    }
                }
            )
        }
    }
}

@Composable
private fun PuntoEnVivo() {
    val transicion = rememberInfiniteTransition(label = "vivo")
    val alfa by transicion.animateFloat(
        initialValue = 1f, targetValue = 0.25f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "alfa"
    )
    Box(Modifier.size(12.dp).alpha(alfa).clip(CircleShape).background(Color(0xFF5BE38A)))
}

@Composable
private fun TarjetaSeleccionado(
    est: Establecimiento,
    nuevo: Boolean,
    onCerrar: () -> Unit,
    onVerMenu: () -> Unit,
    onComoLlegar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    if (nuevo) Text("NUEVO", color = TealMarca, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                    Text(est.nombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                EstadoBadge(est.abierta)
                IconButton(onClick = onCerrar) { Icon(Icons.Filled.Close, "Cerrar") }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Estrellas(est.calificacion, 15.dp)
                Spacer(Modifier.width(6.dp))
                Text(if (est.resenas == 0) "Sin reseñas · ${est.horarioTexto}" else "${"%.1f".format(est.calificacion)} · ${est.horarioTexto}", style = MaterialTheme.typography.bodySmall)
            }
            Text(est.direccion, style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
            if (est.registradoPor != null) {
                Text("Registrado por ${est.registradoPor}", style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onComoLlegar, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Filled.Directions, null, Modifier.size(18.dp)); Spacer(Modifier.width(4.dp)); Text("Cómo llegar")
                }
                Button(onClick = onVerMenu, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Filled.RestaurantMenu, null, Modifier.size(18.dp)); Spacer(Modifier.width(4.dp)); Text("Ver menú")
                }
            }
        }
    }
}

@Composable
private fun FormularioRegistro(onGuardar: (FormularioEstablecimiento) -> Unit) {
    var f by remember { mutableStateOf(FormularioEstablecimiento()) }
    var error by remember { mutableStateOf<String?>(null) }
    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).imePadding().padding(horizontal = 20.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Registrar establecimiento", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Text("Aparecerá al instante en el mapa y en la lista de todos los usuarios.", color = TextoSecundario, style = MaterialTheme.typography.bodySmall)
        OutlinedTextField(f.nombre, { f = f.copy(nombre = it) }, label = { Text("Nombre *") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("reg_nombre"))
        OutlinedTextField(f.direccion, { f = f.copy(direccion = it) }, label = { Text("Dirección o referencia *") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("reg_direccion"))
        OutlinedTextField(f.descripcion, { f = f.copy(descripcion = it) }, label = { Text("Descripción") }, modifier = Modifier.fillMaxWidth())
        Text("Categorías *", fontWeight = FontWeight.SemiBold)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(CATEGORIAS) { c ->
                val sel = c in f.categorias
                FilterChip(
                    selected = sel,
                    onClick = { f = f.copy(categorias = if (sel) f.categorias - c else f.categorias + c) },
                    label = { Text(c) },
                    leadingIcon = if (sel) { { Icon(Icons.Filled.Check, null, Modifier.size(16.dp)) } } else null,
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DoradoMarca, selectedLabelColor = TextoPrincipal)
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(f.precioMin, { f = f.copy(precioMin = it.filter(Char::isDigit)) }, label = { Text("Precio mín. *") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
            OutlinedTextField(f.precioMax, { f = f.copy(precioMax = it.filter(Char::isDigit)) }, label = { Text("Precio máx. *") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(f.apertura, { f = f.copy(apertura = it) }, label = { Text("Abre (HH:mm)") }, singleLine = true, modifier = Modifier.weight(1f))
            OutlinedTextField(f.cierre, { f = f.copy(cierre = it) }, label = { Text("Cierra (HH:mm)") }, singleLine = true, modifier = Modifier.weight(1f))
        }
        Text("Producto destacado (opcional)", fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(f.producto, { f = f.copy(producto = it) }, label = { Text("Producto") }, singleLine = true, modifier = Modifier.weight(2f))
            OutlinedTextField(f.precioProducto, { f = f.copy(precioProducto = it.filter(Char::isDigit)) }, label = { Text("Precio") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
        }
        if (error != null) {
            Text(error!!, color = RojoCerrada, fontWeight = FontWeight.SemiBold, modifier = Modifier.testTag("reg_error"))
        }
        Button(onClick = {
            val r = ValidadorEstablecimiento.validar(f, 0.0, 0.0)
            error = (r as? com.example.unifood.domain.Resultado.Error)?.mensaje
            if (error == null) onGuardar(f)
        }, modifier = Modifier.fillMaxWidth().height(52.dp).testTag("reg_guardar"), shape = RoundedCornerShape(14.dp)) {
            Icon(Icons.Filled.Add, null); Spacer(Modifier.width(6.dp)); Text("Registrar en el mapa", fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(24.dp))
    }
}
