package com.example.unifood.ui.pedidos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.unifood.domain.EstadoPedido
import com.example.unifood.domain.Pedido
import com.example.unifood.ui.AppViewModelProvider
import com.example.unifood.ui.components.EstadoVacio
import com.example.unifood.ui.components.TituloPantalla
import com.example.unifood.ui.theme.DoradoOscuro
import com.example.unifood.ui.theme.TealMarca
import com.example.unifood.ui.theme.TextoSecundario
import com.example.unifood.ui.theme.VerdeAbierta
import com.example.unifood.ui.theme.VerdeAbiertaFondo
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PedidosScreen(viewModel: PedidosViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize()) {
        TituloPantalla("Mis pedidos", "El estado se actualiza automáticamente")
        if (!state.cargando && state.activos.isEmpty() && state.historial.isEmpty()) {
            EstadoVacio(Icons.Outlined.Receipt, "Todavía no has pedido nada", "Abre el menú de una cafetería y arma tu primer pedido.")
            return@Column
        }
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (state.activos.isNotEmpty()) {
                item { Text("En curso", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold) }
                items(state.activos, key = { it.id }) { PedidoCard(it) }
            }
            if (state.historial.isNotEmpty()) {
                item { Text("Listos / historial", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold) }
                items(state.historial, key = { it.id }) { PedidoCard(it) }
            }
        }
    }
}

@Composable
private fun PedidoCard(p: Pedido) {
    val fechaCreacion = remember(p.creadoEn) { SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()).format(Date(p.creadoEn)) }
    val (icono, color, fondo) = when (p.estado) {
        EstadoPedido.PENDIENTE -> Triple(Icons.Filled.HourglassTop, DoradoOscuro, Color(0xFFFFEFC7))
        EstadoPedido.EN_PREPARACION -> Triple(Icons.Filled.LocalFireDepartment, TealMarca, MaterialTheme.colorScheme.primaryContainer)
        EstadoPedido.LISTO -> Triple(Icons.Filled.CheckCircle, VerdeAbierta, VerdeAbiertaFondo)
    }
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Pedido #${p.id} · ${p.establecimientoNombre}", fontWeight = FontWeight.Bold)
                    Text(fechaCreacion, style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
                }
                Surface(color = fondo, shape = RoundedCornerShape(50)) {
                    Row(Modifier.padding(horizontal = 10.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(icono, null, tint = color, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(p.estado.etiqueta, color = color, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(p.detalle, style = MaterialTheme.typography.bodyMedium)
            Text(
                "${p.entrega} · ${p.fecha?.let { "$it " } ?: ""}${p.hora} · ${p.metodoPago}",
                style = MaterialTheme.typography.bodySmall, color = TextoSecundario
            )
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { p.estado.progreso },
                modifier = Modifier.fillMaxWidth().height(6.dp),
                color = color,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            Text("Total: \$${p.total}", fontWeight = FontWeight.Bold, color = TealMarca)
        }
    }
}
