package com.example.unifood

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

data class Cafeteria(
    val id: String,
    val nombre: String,
    val calificacion: Double,
    val resenas: Int,
    val direccion: String,
    val abierta: Boolean,
    val categorias: List<String>,
    val precioMin: Int,
    val precioMax: Int,
    val color: Long,
    val lat: Double,
    val lng: Double
)

data class Producto(
    val id: String,
    val cafeteriaId: String,
    val nombre: String,
    val precio: Int,
    val calificacion: Double,
    val descripcion: String,
    val color: Long
)

enum class EstadoPedido(val etiqueta: String) {
    RECIBIDO("Recibido"),
    EN_PREPARACION("En preparación"),
    LISTO("Listo para recoger"),
    ENTREGADO("Entregado")
}

data class Pedido(
    val id: Long,
    val cafeteria: String,
    val producto: String,
    val cantidad: Int,
    val total: Int,
    val entrega: String,
    val hora: String,
    val fecha: String,
    val metodoPago: String,
    val estado: EstadoPedido,
    val creadoEn: Long = System.currentTimeMillis()
)

data class Usuario(val nombre: String, val correo: String)

object SampleData {
    val cafeterias = listOf(
        Cafeteria("ing", "Cafetería de Ingeniería", 4.5, 18, "Edificio de Ingeniería, Campus Culiacán", true, listOf("Desayuno", "Comida Mexicana"), 35, 120, 0xFF8D6E63, 24.7277, -107.3836),
        Cafeteria("ciencias", "Cafetería de Ciencias", 4.5, 18, "Edificio de Ciencias, Campus Culiacán", true, listOf("Desayuno", "Bebidas"), 25, 90, 0xFF6D8B74, 24.7288, -107.3818),
        Cafeteria("central", "Cafetería Central", 4.0, 31, "Plaza central, Ciudad Universitaria", false, listOf("Comida Mexicana", "Bebidas"), 40, 150, 0xFF7986CB, 24.7268, -107.3825),
        Cafeteria("derecho", "Snack Derecho", 4.2, 12, "Facultad de Derecho, Campus Culiacán", true, listOf("Desayuno", "Comida Mexicana"), 30, 85, 0xFFBCAAA4, 24.7295, -107.3845)
    )

    val productos = listOf(
        Producto("p1", "ing", "Torta Cubana", 85, 4.0, "Más pedido en Ingeniería", 0xFFE57373),
        Producto("p2", "ing", "Burrito de Machaca", 55, 5.0, "Favorito de la semana", 0xFFFFB74D),
        Producto("p3", "ing", "Agua de Jamaica", 20, 4.3, "Bebida fresca", 0xFFCE93D8),
        Producto("p4", "ciencias", "Café Americano", 25, 4.5, "Más pedido en Ciencias", 0xFFA1887F),
        Producto("p5", "ciencias", "Ensalada César", 70, 4.0, "Ligera y fresca", 0xFF81C784),
        Producto("p6", "ciencias", "Sandwich Integral", 45, 4.1, "Desayuno rápido", 0xFFFFCC80),
        Producto("p7", "central", "Tacos Dorados", 50, 4.2, "Comida Mexicana", 0xFFFFB74D),
        Producto("p8", "central", "Licuado de Fresa", 35, 4.4, "Bebida natural", 0xFFF48FB1),
        Producto("p9", "derecho", "Molletes", 40, 4.0, "Desayuno clásico", 0xFFFFE082),
        Producto("p10", "derecho", "Chilaquiles", 60, 4.6, "Especialidad", 0xFFA5D6A7)
    )

    fun productosDe(cafeteriaId: String) = productos.filter { it.cafeteriaId == cafeteriaId }
}

class AppStore(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences("unifood_prefs", Context.MODE_PRIVATE)

    var usuario by mutableStateOf<Usuario?>(null)
        private set
    var notificacionesActivas by mutableStateOf(prefs.getBoolean("notificaciones", true))
        private set
    val favoritos = mutableStateListOf<String>().also {
        it.addAll(prefs.getStringSet("favoritos", emptySet()) ?: emptySet())
    }
    val pedidos = mutableStateListOf<Pedido>()
    val calificaciones = mutableStateListOf<Pair<String, Int>>().also { list ->
        val raw = prefs.getString("calificaciones", "") ?: ""
        raw.lines().filter { it.contains("=") }.forEach { line ->
            val parts = line.split("=")
            if (parts.size == 2) runCatching { list.add(parts[0] to parts[1].toInt()) }
        }
    }

    init {
        val nombre = prefs.getString("user_nombre", null)
        val correo = prefs.getString("user_correo", null)
        if (!nombre.isNullOrBlank() && !correo.isNullOrBlank()) {
            usuario = Usuario(nombre, correo)
        }
        cargarPedidos()
        crearCanalNotificaciones()
    }

    fun login(correo: String, password: String): String? {
        val storedCorreo = prefs.getString("account_correo", null)
        val storedPass = prefs.getString("account_pass", null)
        val storedNombre = prefs.getString("account_nombre", null)
        if (storedCorreo == null) return "No hay cuenta registrada. Crea una cuenta."
        if (storedCorreo != correo.trim().lowercase() || storedPass != password) return "Correo o contraseña incorrectos."
        val user = Usuario(storedNombre ?: "Estudiante", storedCorreo)
        usuario = user
        prefs.edit().putString("user_nombre", user.nombre).putString("user_correo", user.correo).apply()
        return null
    }

    fun registrar(nombre: String, correo: String, password: String): String? {
        prefs.edit()
            .putString("account_nombre", nombre.trim())
            .putString("account_correo", correo.trim().lowercase())
            .putString("account_pass", password)
            .putString("user_nombre", nombre.trim())
            .putString("user_correo", correo.trim().lowercase())
            .apply()
        usuario = Usuario(nombre.trim(), correo.trim().lowercase())
        return null
    }

    fun logout() {
        usuario = null
        prefs.edit().remove("user_nombre").remove("user_correo").apply()
    }

    fun setNotificaciones(activo: Boolean) {
        notificacionesActivas = activo
        prefs.edit().putBoolean("notificaciones", activo).apply()
    }

    fun toggleFavorito(cafeteriaId: String) {
        if (cafeteriaId in favoritos) favoritos.remove(cafeteriaId) else favoritos.add(cafeteriaId)
        prefs.edit().putStringSet("favoritos", favoritos.toSet()).apply()
    }

    fun esFavorito(cafeteriaId: String) = cafeteriaId in favoritos

    fun calificar(cafeteriaId: String, estrellas: Int) {
        calificaciones.removeAll { it.first == cafeteriaId }
        calificaciones.add(cafeteriaId to estrellas)
        prefs.edit().putString("calificaciones", calificaciones.joinToString("\n") { "${it.first}=${it.second}" }).apply()
    }

    fun calificacionDe(cafeteriaId: String): Int = calificaciones.firstOrNull { it.first == cafeteriaId }?.second ?: 0

    fun agregarPedido(pedido: Pedido) {
        pedidos.add(0, pedido)
        guardarPedidos()
        notificar("Pedido recibido", "Tu pedido de ${pedido.producto} en ${pedido.cafeteria} fue recibido. Total \$${pedido.total}.")
    }

    fun avanzarEstado(pedidoId: Long) {
        val idx = pedidos.indexOfFirst { it.id == pedidoId }
        if (idx < 0) return
        val actual = pedidos[idx]
        val next = when (actual.estado) {
            EstadoPedido.RECIBIDO -> EstadoPedido.EN_PREPARACION
            EstadoPedido.EN_PREPARACION -> EstadoPedido.LISTO
            EstadoPedido.LISTO -> EstadoPedido.ENTREGADO
            EstadoPedido.ENTREGADO -> EstadoPedido.ENTREGADO
        }
        if (next == actual.estado) return
        pedidos[idx] = actual.copy(estado = next)
        guardarPedidos()
        notificar("Estado del pedido", "${actual.producto}: ${next.etiqueta}.")
    }

    private fun guardarPedidos() {
        val raw = pedidos.joinToString("\n") {
            listOf(it.id.toString(), esc(it.cafeteria), esc(it.producto), it.cantidad.toString(), it.total.toString(), esc(it.entrega), esc(it.hora), esc(it.fecha), esc(it.metodoPago), it.estado.name).joinToString("|")
        }
        prefs.edit().putString("pedidos", raw).apply()
    }

    private fun cargarPedidos() {
        val raw = prefs.getString("pedidos", null) ?: return
        if (raw.isBlank()) return
        raw.lines().filter { it.isNotBlank() }.forEach { line ->
            val p = line.split("|")
            if (p.size >= 10) {
                runCatching {
                    pedidos.add(
                        Pedido(id = p[0].toLong(), cafeteria = unesc(p[1]), producto = unesc(p[2]), cantidad = p[3].toInt(), total = p[4].toInt(), entrega = unesc(p[5]), hora = unesc(p[6]), fecha = unesc(p[7]), metodoPago = unesc(p[8]), estado = EstadoPedido.valueOf(p[9]))
                    )
                }
            }
        }
    }

    private fun esc(s: String) = s.replace("|", "/").replace("\n", " ")
    private fun unesc(s: String) = s

    private fun crearCanalNotificaciones() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "Pedidos UniFood", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "Actualizaciones del estado de tus pedidos"
            }
            val manager = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    fun notificar(titulo: String, mensaje: String) {
        if (!notificacionesActivas) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(appContext, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
        }
        val notif = NotificationCompat.Builder(appContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(titulo)
            .setContentText(mensaje)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        runCatching {
            NotificationManagerCompat.from(appContext).notify((System.currentTimeMillis() % 100000).toInt(), notif)
        }
    }

    companion object {
        const val CHANNEL_ID = "unifood_pedidos"
    }
}
