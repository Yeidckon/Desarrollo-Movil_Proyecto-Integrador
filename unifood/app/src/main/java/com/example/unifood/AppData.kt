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

data class ProductoVendedor(
    val id: Long,
    val nombre: String,
    val precio: Int,
    val descripcion: String,
    val vendedor: String
)

data class VendedorAmbulante(
    val nombre: String,
    val lat: Double,
    val lng: Double,
    val productos: List<ProductoVendedor>
)

object SampleData {
    // Coordenadas alrededor de la UAS Universidad Autónoma de Los Mochis (zona campus)
    val cafeterias = listOf(
        Cafeteria("ing", "Cafetería Ingeniería UAM", 4.5, 18, "Facultad de Ingeniería, UAS Los Mochis", true, listOf("Desayuno", "Comida Mexicana"), 35, 120, 0xFF8D6E63, 25.8138, -108.9858),
        Cafeteria("enf", "Cafetería Enfermería UAM", 4.3, 12, "Facultad de Enfermería, UAS Los Mochis", true, listOf("Desayuno", "Bebidas"), 25, 90, 0xFF6D8B74, 25.8126, -108.9872),
        Cafeteria("prepa1", "Cafetería Prepa UAM Norte", 4.1, 22, "Preparatoria UAS, zona norte, Los Mochis", true, listOf("Desayuno", "Bebidas"), 20, 80, 0xFF7986CB, 25.8152, -108.9845),
        Cafeteria("prepa2", "Cafetería Prepa UAM Sur", 4.0, 15, "Preparatoria UAS, zona sur, Los Mochis", false, listOf("Comida Mexicana", "Bebidas"), 30, 95, 0xFFBCAAA4, 25.8146, -108.9869),
        Cafeteria("med", "Cafetería Medicina UAM", 4.6, 20, "Facultad de Medicina, UAS Los Mochis", true, listOf("Desayuno", "Comida Mexicana"), 35, 110, 0xFF9575CD, 25.8120, -108.9848),
        Cafeteria("der", "Cafetería Derecho UAM", 4.2, 10, "Facultad de Derecho, UAS Los Mochis", true, listOf("Desayuno", "Comida Mexicana"), 30, 100, 0xFF4DB6AC, 25.8132, -108.9835),
        Cafeteria("ts", "Cafetería Trabajo Social UAM", 4.4, 9, "Facultad de Trabajo Social, UAS Los Mochis", true, listOf("Desayuno", "Bebidas"), 25, 85, 0xFFFFB74D, 25.8115, -108.9860)
    )

    val productos = listOf(
        Producto("p1", "ing", "Torta Cubana", 85, 4.0, "Más pedido en Ingeniería", 0xFFE57373),
        Producto("p2", "ing", "Burrito de Machaca", 55, 5.0, "Favorito de la semana", 0xFFFFB74D),
        Producto("p3", "ing", "Agua de Jamaica", 20, 4.3, "Bebida fresca", 0xFFCE93D8),

        Producto("p4", "enf", "Sándwich de Pollo", 45, 4.4, "Ligero y rápido", 0xFFA5D6A7),
        Producto("p5", "enf", "Ensalada César", 70, 4.2, "Fresca del día", 0xFF81C784),
        Producto("p6", "enf", "Café Americano", 25, 4.5, "Para tus guardias", 0xFFA1887F),

        Producto("p7", "prepa1", "Molletes", 40, 4.1, "Desayuno clásico", 0xFFFFE082),
        Producto("p8", "prepa1", "Licuado de Fresa", 35, 4.4, "Bebida natural", 0xFFF48FB1),
        Producto("p9", "prepa1", "Hot Dog", 30, 4.0, "Snack rápido", 0xFFFFCC80),

        Producto("p10", "prepa2", "Tacos Dorados", 50, 4.2, "Comida mexicana", 0xFFFFB74D),
        Producto("p11", "prepa2", "Chilaquiles", 60, 4.6, "Especialidad", 0xFFA5D6A7),
        Producto("p12", "prepa2", "Agua de Horchata", 20, 4.3, "Bebida fresca", 0xFFB3E5FC),

        Producto("p13", "med", "Wrap de Pollo", 65, 4.5, "Saludable", 0xFFC5E1A5),
        Producto("p14", "med", "Jugo Verde", 30, 4.3, "Natural", 0xFF80CBC4),
        Producto("p15", "med", "Burrito de Machaca", 55, 4.7, "Favorito", 0xFFFFB74D),

        Producto("p16", "der", "Sincronizadas", 55, 4.2, "Porción grande", 0xFFFFF59D),
        Producto("p17", "der", "Café Latte", 35, 4.4, "Para estudiar", 0xFFBCAAA4),
        Producto("p18", "der", "Torta Cubana", 85, 4.1, "Bien servida", 0xFFE57373),

        Producto("p19", "ts", "Quesadillas", 40, 4.3, "Con queso", 0xFFFFE082),
        Producto("p20", "ts", "Fruta de Temporada", 30, 4.5, "Fresca", 0xFFAED581),
        Producto("p21", "ts", "Té Helado", 20, 4.0, "Refrescante", 0xFFB2EBF2)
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
    var esVendedorAmbulante by mutableStateOf(prefs.getBoolean("es_vendedor", false))
        private set
    var miUbicacionLat by mutableStateOf<Double?>(prefs.getString("mi_lat", null)?.toDoubleOrNull())
        private set
    var miUbicacionLng by mutableStateOf<Double?>(prefs.getString("mi_lng", null)?.toDoubleOrNull())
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
    val misProductos = mutableStateListOf<ProductoVendedor>().also { list ->
        val raw = prefs.getString("mis_productos", "") ?: ""
        raw.lines().filter { it.isNotBlank() }.forEach { line ->
            val p = line.split("|")
            if (p.size >= 4) runCatching { list.add(ProductoVendedor(p[0].toLong(), unesc(p[1]), p[2].toInt(), unesc(p[3]), "")) }
        }
    }
    val vendedores = mutableStateListOf<VendedorAmbulante>().also { list ->
        val raw = prefs.getString("vendedores", "") ?: ""
        raw.lines().filter { it.isNotBlank() }.forEach { line ->
            val p = line.split("|")
            // nombre|lat|lng|nombreProd~precio~desc;;...
            if (p.size >= 3) runCatching {
                val prods = if (p.size >= 4 && p[3].isNotBlank()) p[3].split(";;").filter { it.isNotBlank() }.mapNotNull { pr ->
                    val x = pr.split("~"); if (x.size >= 3) ProductoVendedor(System.nanoTime(), unesc(x[0]), x[1].toInt(), unesc(x[2]), unesc(p[0])) else null
                } else emptyList()
                list.add(VendedorAmbulante(unesc(p[0]), p[1].toDouble(), p[2].toDouble(), prods))
            }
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

    fun setVendedorAmbulante(activo: Boolean) {
        esVendedorAmbulante = activo
        prefs.edit().putBoolean("es_vendedor", activo).apply()
        publicarMiVendedor()
    }

    fun setMiUbicacion(lat: Double, lng: Double) {
        miUbicacionLat = lat
        miUbicacionLng = lng
        prefs.edit().putString("mi_lat", lat.toString()).putString("mi_lng", lng.toString()).apply()
        publicarMiVendedor()
    }

    fun agregarMiProducto(nombre: String, precio: Int, descripcion: String) {
        misProductos.add(ProductoVendedor(System.currentTimeMillis(), nombre.trim(), precio, descripcion.trim(), usuario?.nombre ?: "Vendedor"))
        guardarMisProductos()
        publicarMiVendedor()
    }

    fun eliminarMiProducto(id: Long) {
        misProductos.removeAll { it.id == id }
        guardarMisProductos()
        publicarMiVendedor()
    }

    private fun guardarMisProductos() {
        val raw = misProductos.joinToString("\n") { "${it.id}|${esc(it.nombre)}|${it.precio}|${esc(it.descripcion)}" }
        prefs.edit().putString("mis_productos", raw).apply()
    }

    private fun guardarVendedores() {
        val raw = vendedores.joinToString("\n") { v ->
            val prods = v.productos.joinToString(";;") { "${esc(it.nombre)}~${it.precio}~${esc(it.descripcion)}" }
            "${esc(v.nombre)}|${v.lat}|${v.lng}|$prods"
        }
        prefs.edit().putString("vendedores", raw).apply()
    }

    private fun publicarMiVendedor() {
        val u = usuario ?: return
        vendedores.removeAll { it.nombre == u.nombre }
        if (esVendedorAmbulante && miUbicacionLat != null && miUbicacionLng != null) {
            val prods = misProductos.map { it.copy(vendedor = u.nombre) }
            vendedores.add(VendedorAmbulante(u.nombre, miUbicacionLat!!, miUbicacionLng!!, prods))
        }
        guardarVendedores()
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
        notificar("Pedido recibido", "Tu pedido de ${pedido.producto} en ${pedido.cafeteria} fue recibido. Total $${pedido.total}.")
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
