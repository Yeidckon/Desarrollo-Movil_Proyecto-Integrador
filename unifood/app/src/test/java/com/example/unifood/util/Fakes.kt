package com.example.unifood.util

import com.example.unifood.data.prefs.PreferenciasRepository
import com.example.unifood.data.repository.AuthRepository
import com.example.unifood.data.repository.EstablecimientoRepository
import com.example.unifood.data.repository.NuevoPedido
import com.example.unifood.data.repository.PedidoRepository
import com.example.unifood.data.repository.PedidoScheduler
import com.example.unifood.domain.EstadoPedido
import com.example.unifood.domain.Establecimiento
import com.example.unifood.domain.NuevoEstablecimiento
import com.example.unifood.domain.Pedido
import com.example.unifood.domain.Producto
import com.example.unifood.domain.Resena
import com.example.unifood.domain.Resultado
import com.example.unifood.domain.Usuario
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.Dispatchers
import org.junit.rules.TestWatcher
import org.junit.runner.Description

/** Sustituye Dispatchers.Main (usado por viewModelScope) por un despachador de prueba. */
class MainDispatcherRule(val dispatcher: TestDispatcher = UnconfinedTestDispatcher()) : TestWatcher() {
    override fun starting(description: Description) = Dispatchers.setMain(dispatcher)
    override fun finished(description: Description) = Dispatchers.resetMain()
}

val USUARIO_PRUEBA = Usuario(1, "Ana López", "ana@uas.edu.mx")

fun est(
    id: Long,
    nombre: String,
    abierta: Boolean = true,
    categorias: List<String> = listOf("Desayuno"),
    precioMin: Int = 30,
    precioMax: Int = 90,
    favorito: Boolean = false
) = Establecimiento(
    id = id, nombre = nombre, descripcion = "", direccion = "Campus",
    latitud = 25.81, longitud = -108.98, categorias = categorias,
    precioMin = precioMin, precioMax = precioMax, horaApertura = 420, horaCierre = 1200,
    colorArgb = 0xFF000000, calificacion = 4.0, resenas = 10, abierta = abierta, esFavorito = favorito
)

fun prod(id: Long, nombre: String, precio: Int, establecimientoId: Long = 1) =
    Producto(id, establecimientoId, nombre, "", precio, "General", 4.0, false, 0xFF000000)

/** Los mismos 4 establecimientos de los datos iniciales (para T-01 a T-10). */
val DATOS_CAMPUS = listOf(
    est(1, "Cafetería de Ingeniería", true, listOf("Desayuno", "Comida Mexicana"), 35, 120),
    est(2, "Cafetería de Ciencias", true, listOf("Desayuno", "Bebidas", "Saludable"), 25, 90),
    est(3, "Cafetería Central", false, listOf("Comida Mexicana", "Bebidas"), 40, 150),
    est(4, "Snack Derecho", true, listOf("Desayuno", "Comida Mexicana", "Snacks"), 30, 85)
)

class FakeAuthRepository(inicial: Usuario? = USUARIO_PRUEBA) : AuthRepository {
    private val usuario = MutableStateFlow(inicial)
    val registrados = mutableMapOf("demo@uas.edu.mx" to ("unifood123" to Usuario(9, "Demo", "demo@uas.edu.mx")))
    override val usuarioActual: Flow<Usuario?> = usuario.asStateFlow()

    override suspend fun iniciarSesion(correo: String, contrasena: String): Resultado<Usuario> {
        val (pass, u) = registrados[correo.trim().lowercase()] ?: return Resultado.Error("No existe una cuenta con ese correo")
        if (pass != contrasena) return Resultado.Error("Contraseña incorrecta")
        usuario.value = u
        return Resultado.Exito(u)
    }

    override suspend fun registrar(nombre: String, correo: String, contrasena: String): Resultado<Usuario> {
        if (registrados.containsKey(correo.lowercase())) return Resultado.Error("Ese correo ya está registrado")
        val u = Usuario(registrados.size + 10L, nombre, correo.lowercase())
        registrados[correo.lowercase()] = contrasena to u
        usuario.value = u
        return Resultado.Exito(u)
    }

    override suspend fun cerrarSesion() {
        usuario.value = null
    }
}

class FakeEstablecimientoRepository(
    iniciales: List<Establecimiento> = DATOS_CAMPUS,
    private val menu: List<Producto> = emptyList()
) : EstablecimientoRepository {
    val lista = MutableStateFlow(iniciales)
    val calificaciones = mutableListOf<Triple<Long, Int, String>>()

    override fun observarEstablecimientos(usuarioId: Long) = lista.asStateFlow()
    override fun observarEstablecimiento(id: Long, usuarioId: Long) = lista.map { l -> l.firstOrNull { it.id == id } }
    override fun observarMenu(establecimientoId: Long) = MutableStateFlow(menu.filter { it.establecimientoId == establecimientoId })
    override fun observarResenas(establecimientoId: Long): Flow<List<Resena>> = MutableStateFlow(emptyList())
    override fun observarPopulares(): Flow<List<Producto>> = MutableStateFlow(menu.take(2))
    override fun observarCantidadCalificaciones(usuarioId: Long): Flow<Int> = MutableStateFlow(calificaciones.size)

    override suspend fun alternarFavorito(usuarioId: Long, establecimientoId: Long): Resultado<Boolean> {
        var nuevo = false
        lista.update { l -> l.map { if (it.id == establecimientoId) it.copy(esFavorito = !it.esFavorito).also { e -> nuevo = e.esFavorito } else it } }
        return Resultado.Exito(nuevo)
    }

    override suspend fun calificar(usuario: Usuario, establecimientoId: Long, estrellas: Int, comentario: String): Resultado<Unit> {
        if (estrellas !in 1..5) return Resultado.Error("Elige de 1 a 5 estrellas")
        calificaciones += Triple(establecimientoId, estrellas, comentario)
        return Resultado.Exito(Unit)
    }

    override suspend fun registrar(nuevo: NuevoEstablecimiento, usuario: Usuario): Resultado<Long> {
        val id = (lista.value.maxOfOrNull { it.id } ?: 0) + 1
        lista.update { it + est(id, nuevo.nombre, categorias = nuevo.categorias).copy(registradoPor = usuario.nombre) }
        return Resultado.Exito(id)
    }
}

class FakePedidoRepository : PedidoRepository {
    val pedidos = MutableStateFlow<List<Pedido>>(emptyList())

    override fun observarPedidos(usuarioId: Long): Flow<List<Pedido>> = pedidos.asStateFlow()

    override suspend fun crear(pedido: NuevoPedido): Resultado<Long> {
        if (pedido.total <= 0) return Resultado.Error("El carrito está vacío")
        val id = pedidos.value.size + 1L
        pedidos.update {
            it + Pedido(id, pedido.establecimientoId, pedido.establecimientoNombre, pedido.detalle, pedido.total,
                pedido.entrega, pedido.hora, pedido.fecha, pedido.metodoPago, EstadoPedido.PENDIENTE, 0L)
        }
        return Resultado.Exito(id)
    }

    override suspend fun obtener(id: Long) = pedidos.value.firstOrNull { it.id == id }

    override suspend fun actualizarEstado(id: Long, estado: EstadoPedido): Boolean {
        pedidos.update { l -> l.map { if (it.id == id) it.copy(estado = estado) else it } }
        return true
    }
}

class FakeScheduler : PedidoScheduler {
    val programados = mutableListOf<Long>()
    override fun programarSeguimiento(pedidoId: Long) {
        programados += pedidoId
    }
}

class FakePreferencias : PreferenciasRepository {
    val sesion = MutableStateFlow<Long?>(null)
    val notif = MutableStateFlow(true)
    override val usuarioSesionId: Flow<Long?> = sesion
    override val notificaciones: Flow<Boolean> = notif
    override suspend fun guardarSesion(usuarioId: Long?) { sesion.value = usuarioId }
    override suspend fun setNotificaciones(activas: Boolean) { notif.value = activas }
}
