package com.example.unifood.ui.perfil

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.unifood.ui.AppViewModelProvider
import com.example.unifood.ui.components.TituloPantalla
import com.example.unifood.ui.theme.DoradoMarca
import com.example.unifood.ui.theme.RojoCerrada
import com.example.unifood.ui.theme.TealMarca
import com.example.unifood.ui.theme.TealOscuro
import com.example.unifood.ui.theme.TextoPrincipal
import com.example.unifood.ui.theme.TextoSecundario

@Composable
fun PerfilScreen(viewModel: PerfilViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var confirmarSalida by rememberSaveable { mutableStateOf(false) }
    val permisoNotificaciones = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        viewModel.setNotificaciones(concedido)
    }

    Column(Modifier.fillMaxSize()) {
        TituloPantalla("Perfil")
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val u = state.usuario
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(60.dp).background(TealOscuro, CircleShape), contentAlignment = Alignment.Center) {
                        Text(
                            u?.nombre?.split(" ")?.take(2)?.joinToString("") { it.take(1) }?.uppercase() ?: "",
                            color = DoradoMarca, fontWeight = FontWeight.Bold, fontSize = 22.sp
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(u?.nombre ?: "", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, modifier = Modifier.testTag("perfil_nombre"))
                        Text(u?.correo ?: "", color = TextoSecundario, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Estadistica("Pedidos", state.pedidos, Modifier.weight(1f))
                Estadistica("Favoritos", state.favoritos, Modifier.weight(1f))
                Estadistica("Reseñas", state.calificaciones, Modifier.weight(1f))
            }

            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Notifications, null, tint = TealMarca)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Notificaciones del pedido", fontWeight = FontWeight.SemiBold)
                        Text(
                            if (state.notificaciones) "Te avisaremos cuando tu pedido cambie de estado" else "Notificaciones desactivadas",
                            style = MaterialTheme.typography.bodySmall, color = TextoSecundario
                        )
                    }
                    Switch(
                        checked = state.notificaciones,
                        onCheckedChange = { activar ->
                            if (activar && Build.VERSION.SDK_INT >= 33) {
                                permisoNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                viewModel.setNotificaciones(activar)
                            }
                        },
                        modifier = Modifier.testTag("switch_notificaciones")
                    )
                }
            }

            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Security, null, tint = TealOscuro)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        "Tu contraseña se guarda con hash PBKDF2 y sal única; la sesión se conserva con DataStore.",
                        style = MaterialTheme.typography.bodySmall, color = TealOscuro
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = { confirmarSalida = true },
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("boton_cerrar_sesion"),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = RojoCerrada),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, null)
                Spacer(Modifier.width(8.dp))
                Text("Cerrar sesión", fontWeight = FontWeight.SemiBold)
            }
            Text("UniFood v1.1.0", color = TextoSecundario, style = MaterialTheme.typography.bodySmall, modifier = Modifier.align(Alignment.CenterHorizontally))
        }
    }

    if (confirmarSalida) {
        AlertDialog(
            onDismissRequest = { confirmarSalida = false },
            title = { Text("¿Cerrar sesión?") },
            text = { Text("Tus favoritos, reseñas y pedidos quedarán guardados en tu cuenta.") },
            confirmButton = {
                TextButton(onClick = { confirmarSalida = false; viewModel.cerrarSesion() }) { Text("Cerrar sesión", color = RojoCerrada) }
            },
            dismissButton = { TextButton(onClick = { confirmarSalida = false }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun Estadistica(etiqueta: String, valor: Int, modifier: Modifier = Modifier) {
    Card(modifier, shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxWidth().padding(vertical = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$valor", fontWeight = FontWeight.Bold, fontSize = 24.sp, color = TealMarca)
            Text(etiqueta, style = MaterialTheme.typography.bodySmall, color = TextoPrincipal)
        }
    }
}

