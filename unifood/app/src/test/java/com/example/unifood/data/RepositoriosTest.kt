package com.example.unifood.data

import com.example.unifood.data.local.CalificacionDao
import com.example.unifood.data.local.CalificacionEntity
import com.example.unifood.data.local.EstablecimientoDao
import com.example.unifood.data.local.EstablecimientoEntity
import com.example.unifood.data.local.FavoritoDao
import com.example.unifood.data.local.FavoritoEntity
import com.example.unifood.data.local.PedidoDao
import com.example.unifood.data.local.PedidoEntity
import com.example.unifood.data.local.ProductoConEstablecimiento
import com.example.unifood.data.local.ProductoDao
import com.example.unifood.data.local.ProductoEntity
import com.example.unifood.data.local.ResumenCalificacion
import com.example.unifood.data.local.UsuarioDao
import com.example.unifood.data.local.UsuarioEntity
import com.example.unifood.data.repository.NuevoPedido
import com.example.unifood.data.repository.Reloj
import com.example.unifood.data.repository.RoomAuthRepository
import com.example.unifood.data.repository.RoomEstablecimientoRepository
import com.example.unifood.data.repository.RoomPedidoRepository
import com.example.unifood.domain.EstadoPedido
import com.example.unifood.domain.NuevoEstablecimiento
import com.example.unifood.domain.PasswordHasher
import com.example.unifood.domain.Resultado
import com.example.unifood.util.FakePreferencias
import com.example.unifood.util.USUARIO_PRUEBA
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// ---------- DAOs en memoria: prueban el repositorio sin SQLite ni emulador ----------

private class EstablecimientoDaoFalso : EstablecimientoDao {
    val datos = MutableStateFlow<List<EstablecimientoEntity>>(emptyList())
    override fun observarTodos() = datos
    override fun observarPorId(id: Long) = datos.map { l -> l.firstOrNull { it.id == id } }
    override suspend fun insertar(establecimiento: EstablecimientoEntity): Long {
        val id = datos.value.size + 1L
        datos.update { it + establecimiento.copy(id = id) }
        return id
    }
    override suspend fun contar() = datos.value.size
}

private class ProductoDaoFalso : ProductoDao {
    val datos = MutableStateFlow<List<ProductoEntity>>(emptyList())
    override suspend fun insertarTodos(productos: List<ProductoEntity>) = datos.update { it + productos }
    override fun observarMenu(establecimientoId: Long) = datos.map { l -> l.filter { it.establecimientoId == establecimientoId } }
    override fun observarPopulares(): Flow<List<ProductoConEstablecimiento>> = MutableStateFlow(emptyList())
}

private class FavoritoDaoFalso : FavoritoDao {
    val datos = MutableStateFlow<Set<Pair<Long, Long>>>(emptySet())
    override fun observarIds(usuarioId: Long) = datos.map { s -> s.filter { it.first == usuarioId }.map { it.second } }
    override suspend fun existe(usuarioId: Long, establecimientoId: Long) = (usuarioId to establecimientoId) in datos.value
    override suspend fun insertar(favorito: FavoritoEntity) = datos.update { it + (favorito.usuarioId to favorito.establecimientoId) }
    override suspend fun eliminar(usuarioId: Long, establecimientoId: Long) = datos.update { it - (usuarioId to establecimientoId) }
}

private class CalificacionDaoFalso : CalificacionDao {
    val datos = MutableStateFlow<List<CalificacionEntity>>(emptyList())
    override suspend fun guardar(calificacion: CalificacionEntity) = datos.update { l ->
        l.filterNot { it.usuarioId == calificacion.usuarioId && it.establecimientoId == calificacion.establecimientoId } + calificacion
    }
    override fun observarResumen() = datos.map { l ->
        l.groupBy { it.establecimientoId }.map { (id, c) -> ResumenCalificacion(id, c.size, c.sumOf { it.estrellas }) }
    }
    override fun observarDeEstablecimiento(establecimientoId: Long) = datos.map { l -> l.filter { it.establecimientoId == establecimientoId } }
    override fun observarDeUsuario(usuarioId: Long) = datos.map { l -> l.filter { it.usuarioId == usuarioId } }
}

private class UsuarioDaoFalso : UsuarioDao {
    val datos = MutableStateFlow<List<UsuarioEntity>>(emptyList())
    override suspend fun insertar(usuario: UsuarioEntity): Long {
        val id = datos.value.size + 1L
        datos.update { it + usuario.copy(id = id) }
        return id
    }
    override suspend fun buscarPorCorreo(correo: String) = datos.value.firstOrNull { it.correo == correo }
    override fun observarPorId(id: Long) = datos.map { l -> l.firstOrNull { it.id == id } }
    override suspend fun contar() = datos.value.size
}

private class PedidoDaoFalso : PedidoDao {
    val datos = MutableStateFlow<List<PedidoEntity>>(emptyList())
    override suspend fun insertar(pedido: PedidoEntity): Long {
        val id = datos.value.size + 1L
        datos.update { it + pedido.copy(id = id) }
        return id
    }
    override fun observarDeUsuario(usuarioId: Long) = datos.map { l -> l.filter { it.usuarioId == usuarioId } }
    override suspend fun obtener(id: Long) = datos.value.firstOrNull { it.id == id }
    override suspend fun actualizarEstado(id: Long, estado: String): Int {
        var n = 0
        datos.update { l -> l.map { if (it.id == id) { n++; it.copy(estado = estado) } else it } }
        return n
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class EstablecimientoRepositoryTest {
    private val estDao = EstablecimientoDaoFalso()
    private val favDao = FavoritoDaoFalso()
    private val calDao = CalificacionDaoFalso()
    private var minuto = 12 * 60

    private fun repo(dispatcher: kotlinx.coroutines.CoroutineDispatcher) = RoomEstablecimientoRepository(
        estDao, ProductoDaoFalso(), favDao, calDao, Reloj { minuto }, dispatcher
    )

    private suspend fun sembrar() {
        estDao.insertar(
            EstablecimientoEntity(
                nombre = "Cafetería Central", descripcion = "", direccion = "Plaza", latitud = 25.8, longitud = -108.9,
                categorias = "Comida Mexicana|Bebidas", precioMin = 40, precioMax = 150,
                horaApertura = 11 * 60, horaCierre = 15 * 60, colorArgb = 0, calificacionBase = 4.0, resenasBase = 31
            )
        )
    }

    @Test fun estadoAbiertaSeCalculaConElReloj() = runTest {
        sembrar()
        val r = repo(UnconfinedTestDispatcher(testScheduler))
        assertTrue(r.observarEstablecimientos(1).first().single().abierta)
        minuto = 16 * 60
        assertFalse(r.observarEstablecimientos(1).first().single().abierta)
    }

    @Test fun categoriasSeSeparanCorrectamente() = runTest {
        sembrar()
        val e = repo(UnconfinedTestDispatcher(testScheduler)).observarEstablecimientos(1).first().single()
        assertEquals(listOf("Comida Mexicana", "Bebidas"), e.categorias)
    }

    @Test fun alternarFavoritoAgregaYQuita() = runTest {
        sembrar()
        val r = repo(StandardTestDispatcher(testScheduler))
        assertEquals(Resultado.Exito(true), r.alternarFavorito(1, 1))
        assertTrue(r.observarEstablecimientos(1).first().single().esFavorito)
        assertEquals(Resultado.Exito(false), r.alternarFavorito(1, 1))
        assertFalse(r.observarEstablecimientos(1).first().single().esFavorito)
    }

    @Test fun favoritosSonPorUsuario() = runTest {
        sembrar()
        val r = repo(StandardTestDispatcher(testScheduler))
        r.alternarFavorito(1, 1)
        assertFalse(r.observarEstablecimientos(2).first().single().esFavorito)
    }

    @Test fun calificarActualizaPromedioYReseñas() = runTest {
        sembrar()
        val r = repo(StandardTestDispatcher(testScheduler))
        r.calificar(USUARIO_PRUEBA, 1, 5, "Excelente")
        val e = r.observarEstablecimientos(USUARIO_PRUEBA.id).first().single()
        assertEquals(32, e.resenas)
        assertEquals(5, e.miCalificacion)
        assertEquals(4.0, e.calificacion, 0.0) // (4*31+5)/32 = 4.03 → 4.0
    }

    @Test fun calificarDosVecesReemplazaLaAnterior() = runTest {
        sembrar()
        val r = repo(StandardTestDispatcher(testScheduler))
        r.calificar(USUARIO_PRUEBA, 1, 1, "")
        r.calificar(USUARIO_PRUEBA, 1, 4, "Mejoró")
        val e = r.observarEstablecimientos(USUARIO_PRUEBA.id).first().single()
        assertEquals(32, e.resenas)
        assertEquals(4, e.miCalificacion)
    }

    @Test fun calificacionFueraDeRangoEsError() = runTest {
        sembrar()
        val r = repo(StandardTestDispatcher(testScheduler))
        assertTrue(r.calificar(USUARIO_PRUEBA, 1, 0, "") is Resultado.Error)
    }

    @Test fun registrarEstablecimientoApareceEnElFlujo() = runTest {
        sembrar()
        val r = repo(StandardTestDispatcher(testScheduler))
        val nuevo = NuevoEstablecimiento("Lonche express", "", "B5", 25.81, -108.98, listOf("Snacks"),
            20, 70, 8 * 60, 20 * 60, "Lonche de pierna", 45)
        val id = (r.registrar(nuevo, USUARIO_PRUEBA) as Resultado.Exito).dato
        val lista = r.observarEstablecimientos(1).first()
        assertEquals(2, lista.size)
        assertEquals("Ana López", lista.first { it.id == id }.registradoPor)
        assertEquals(1, r.observarMenu(id).first().size)
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class AuthRepositoryTest {
    private val dao = UsuarioDaoFalso()
    private val prefs = FakePreferencias()

    @Test fun registrarGuardaHashYAbreSesion() = runTest {
        val r = RoomAuthRepository(dao, prefs, StandardTestDispatcher(testScheduler))
        val res = r.registrar("Ana López", "ANA@uas.edu.mx", "unifood123")
        assertTrue(res is Resultado.Exito)
        val guardado = dao.datos.value.single()
        assertEquals("ana@uas.edu.mx", guardado.correo)
        assertFalse(guardado.hashContrasena.contains("unifood123"))
        assertEquals(guardado.id, prefs.sesion.value)
        assertEquals("Ana López", r.usuarioActual.first()?.nombre)
    }

    @Test fun correoDuplicadoEsError() = runTest {
        val r = RoomAuthRepository(dao, prefs, StandardTestDispatcher(testScheduler))
        r.registrar("Ana", "ana@uas.edu.mx", "unifood123")
        assertEquals(Resultado.Error("Ese correo ya está registrado"), r.registrar("Otra", "ana@uas.edu.mx", "unifood123"))
    }

    @Test fun loginConContrasenaIncorrecta() = runTest {
        val sal = PasswordHasher.generarSal()
        dao.insertar(UsuarioEntity(nombre = "Demo", correo = "demo@uas.edu.mx", hashContrasena = PasswordHasher.hash("unifood123", sal), sal = sal))
        val r = RoomAuthRepository(dao, prefs, StandardTestDispatcher(testScheduler))
        assertEquals(Resultado.Error("Contraseña incorrecta"), r.iniciarSesion("demo@uas.edu.mx", "otra1234"))
        assertNull(prefs.sesion.value)
    }

    @Test fun loginCorrectoYCerrarSesion() = runTest {
        val sal = PasswordHasher.generarSal()
        dao.insertar(UsuarioEntity(nombre = "Demo", correo = "demo@uas.edu.mx", hashContrasena = PasswordHasher.hash("unifood123", sal), sal = sal))
        val r = RoomAuthRepository(dao, prefs, StandardTestDispatcher(testScheduler))
        assertTrue(r.iniciarSesion(" Demo@UAS.edu.mx ", "unifood123") is Resultado.Exito)
        assertEquals(1L, prefs.sesion.value)
        r.cerrarSesion()
        assertNull(r.usuarioActual.first())
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class PedidoRepositoryTest {
    @Test fun crearYActualizarEstado() = runTest {
        val dao = PedidoDaoFalso()
        val r = RoomPedidoRepository(dao, StandardTestDispatcher(testScheduler))
        val id = (r.crear(NuevoPedido(1, 1, "Central", "1 x Pozole", 85, "Recolección", "13:00", null, "Efectivo")) as Resultado.Exito).dato
        assertEquals(EstadoPedido.PENDIENTE, r.observarPedidos(1).first().single().estado)
        assertTrue(r.actualizarEstado(id, EstadoPedido.LISTO))
        assertEquals(EstadoPedido.LISTO, r.obtener(id)?.estado)
    }

    @Test fun pedidoVacioEsRechazado() = runTest {
        val r = RoomPedidoRepository(PedidoDaoFalso(), StandardTestDispatcher(testScheduler))
        assertEquals(Resultado.Error("El carrito está vacío"), r.crear(NuevoPedido(1, 1, "Central", "", 0, "", "", null, "")))
    }

    @Test fun actualizarPedidoInexistenteDevuelveFalse() = runTest {
        val r = RoomPedidoRepository(PedidoDaoFalso(), StandardTestDispatcher(testScheduler))
        assertFalse(r.actualizarEstado(99, EstadoPedido.LISTO))
    }
}
