package com.example.unifood.ui.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.StarHalf
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.unifood.domain.Establecimiento
import com.example.unifood.ui.theme.EstrellaColor
import com.example.unifood.ui.theme.FavoritoColor
import com.example.unifood.ui.theme.RojoCerrada
import com.example.unifood.ui.theme.RojoCerradaFondo
import com.example.unifood.ui.theme.TextoSecundario
import com.example.unifood.ui.theme.VerdeAbierta
import com.example.unifood.ui.theme.VerdeAbiertaFondo

@Composable
fun Estrellas(calificacion: Double, tamano: Dp = 16.dp) {
    Row(modifier = Modifier.semantics { contentDescription = "Calificación ${"%.1f".format(calificacion)} de 5" }) {
        for (i in 1..5) {
            val icono = when {
                calificacion >= i -> Icons.Filled.Star
                calificacion >= i - 0.5 -> Icons.AutoMirrored.Filled.StarHalf
                else -> Icons.Filled.StarBorder
            }
            Icon(icono, contentDescription = null, tint = EstrellaColor, modifier = Modifier.size(tamano))
        }
    }
}

@Composable
fun FotoPlaceholder(color: Color, icono: ImageVector, modifier: Modifier = Modifier, tamanoIcono: Dp = 32.dp) {
    Box(
        modifier = modifier.background(Brush.linearGradient(listOf(color, color.copy(alpha = 0.65f)))),
        contentAlignment = Alignment.Center
    ) {
        Icon(icono, contentDescription = null, tint = Color.White, modifier = Modifier.size(tamanoIcono))
    }
}

/** Estado de apertura con color + texto (no solo color, por accesibilidad). */
@Composable
fun EstadoBadge(abierta: Boolean) {
    Surface(
        color = if (abierta) VerdeAbiertaFondo else RojoCerradaFondo,
        shape = RoundedCornerShape(50)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(8.dp).clip(RoundedCornerShape(50))
                    .background(if (abierta) VerdeAbierta else RojoCerrada)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                if (abierta) "Abierta" else "Cerrada",
                color = if (abierta) VerdeAbierta else RojoCerrada,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun BotonFavorito(esFavorito: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, tinteInactivo: Color = TextoSecundario) {
    IconButton(onClick = onClick, modifier = modifier) {
        Icon(
            if (esFavorito) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
            contentDescription = if (esFavorito) "Quitar de favoritos" else "Agregar a favoritos",
            tint = if (esFavorito) FavoritoColor else tinteInactivo
        )
    }
}

@Composable
fun EstablecimientoCard(
    establecimiento: Establecimiento,
    onVerMenu: () -> Unit,
    onFavorito: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onVerMenu,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(modifier = Modifier.padding(10.dp)) {
            FotoPlaceholder(
                color = Color(establecimiento.colorArgb),
                icono = Icons.Filled.Restaurant,
                modifier = Modifier.size(width = 96.dp, height = 124.dp).clip(RoundedCornerShape(14.dp))
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.Top) {
                    Text(
                        establecimiento.nombre,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).padding(top = 4.dp)
                    )
                    BotonFavorito(establecimiento.esFavorito, onFavorito, Modifier.size(36.dp))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Estrellas(establecimiento.calificacion)
                    Spacer(Modifier.width(4.dp))
                    Text(
                        if (establecimiento.resenas == 0) "Nuevo · sin reseñas" else "${"%.1f".format(establecimiento.calificacion)} (${establecimiento.resenas})",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
                    Icon(Icons.Filled.Place, null, modifier = Modifier.size(14.dp), tint = TextoSecundario)
                    Spacer(Modifier.width(4.dp))
                    Text(establecimiento.direccion, style = MaterialTheme.typography.bodySmall, color = TextoSecundario, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Schedule, null, modifier = Modifier.size(14.dp), tint = TextoSecundario)
                    Spacer(Modifier.width(4.dp))
                    Text(
                        "${establecimiento.horarioTexto}  ·  \$${establecimiento.precioMin}–\$${establecimiento.precioMax}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextoSecundario
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    EstadoBadge(establecimiento.abierta)
                    Button(
                        onClick = onVerMenu,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                        modifier = Modifier.height(36.dp)
                    ) { Text("Ver menú", fontWeight = FontWeight.SemiBold) }
                }
            }
        }
    }
}

@Composable
fun EstadoVacio(icono: ImageVector, titulo: String, mensaje: String, modifier: Modifier = Modifier, accion: (@Composable () -> Unit)? = null) {
    Column(
        modifier = modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier.size(84.dp).clip(RoundedCornerShape(50)).background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) { Icon(icono, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp)) }
        Spacer(Modifier.height(16.dp))
        Text(titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(mensaje, style = MaterialTheme.typography.bodyMedium, color = TextoSecundario, textAlign = TextAlign.Center)
        if (accion != null) {
            Spacer(Modifier.height(16.dp))
            accion()
        }
    }
}

/** Abre la navegación hacia el establecimiento en la app de mapas instalada (o el navegador). */
fun abrirComoLlegar(context: Context, establecimiento: Establecimiento) {
    val lat = establecimiento.latitud
    val lon = establecimiento.longitud
    val etiqueta = Uri.encode(establecimiento.nombre)
    val geo = Intent(Intent.ACTION_VIEW, Uri.parse("geo:$lat,$lon?q=$lat,$lon($etiqueta)"))
    try {
        context.startActivity(geo)
    } catch (e: ActivityNotFoundException) {
        val web = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://www.google.com/maps/dir/?api=1&destination=$lat,$lon")
        )
        try {
            context.startActivity(web)
        } catch (_: ActivityNotFoundException) {
        }
    }
}
