package com.example.unifood.ui

import androidx.lifecycle.SavedStateHandle
import com.example.unifood.domain.EstadoPedido
import com.example.unifood.ui.auth.AuthViewModel
import com.example.unifood.ui.auth.EstadoSesion
import com.example.unifood.ui.auth.ModoAuth
import com.example.unifood.ui.auth.SesionViewModel
import com.example.unifood.ui.detalle.DetalleViewModel
import com.example.unifood.ui.detalle.EventoDetalle
import com.example.unifood.ui.home.HomeViewModel
import com.example.unifood.ui.mapa.FormularioEstablecimiento
import com.example.unifood.ui.mapa.MapaViewModel
import com.example.unifood.ui.pedidos.PedidosViewModel
import com.example.unifood.ui.perfil.PerfilViewModel
import com.example.unifood.util.FakeAuthRepository
import com.example.unifood.util.FakeEstablecimientoRepository
import com.example.unifood.util.FakePedidoRepository
import com.example.unifood.util.FakePreferencias
import com.example.unifood.util.FakeScheduler
import com.example.unifood.util.MainDispatcherRule
import com.example.unifood.util.est
import com.example.unifood.util.prod
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    @get:Rule val main = MainDispatcherRule()

    private val repo = FakeEstablecimientoRepository()
    private val vm by lazy { HomeViewModel(repo, FakeAuthRepository()) }

    @Test fun estadoInicialMuestraTodos() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        val s = vm.uiState.value
        assertFalse(s.cargando)
        assertEquals(4, s.establecimientos.size)
        assertEquals("Ana", s.nombreUsuario)
    }

    @Test fun filtrosSeAplicanEnElEstado() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        vm.onToggleCerradas()
        assertEquals(listOf("Cafetería Central"), vm.uiState.value.establecimientos.map { it.nombre })
        vm.onToggleCerradas()
        vm.onBusqueda("ciencias")
        assertEquals(1, vm.uiState.value.establecimientos.size)
        vm.limpiarFiltros()
        assertEquals(4, vm.uiState.value.establecimientos.size)
    }

    @Test fun rangoDePrecioYCategoria() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        vm.onToggleCategoria("Bebidas")
        vm.onRangoPrecio(0, 35)
        assertEquals(listOf("Cafetería de Ciencias"), vm.uiState.value.establecimientos.map { it.nombre })
    }

    @Test fun alternarFavoritoEmiteMensajeYFiltraFavoritos() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        vm.alternarFavorito(2)
        assertEquals("Agregado a favoritos", vm.mensajes.first())
        vm.onToggleFavoritos()
        assertEquals(listOf("Cafetería de Ciencias"), vm.uiState.value.establecimientos.map { it.nombre })
    }

    @Test fun nuevoEstablecimientoApareceEnTiempoReal() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        repo.lista.value = repo.lista.value + est(5, "Lonche express")
        assertEquals(5, vm.uiState.value.totalRegistrados)
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {
    @get:Rule val main = MainDispatcherRule()
    private val auth = FakeAuthRepository(inicial = null)
    private val vm by lazy { AuthViewModel(auth) }

    @Test fun camposVaciosMuestranErrores() {
        vm.enviar()
        val s = vm.uiState.value
        assertEquals("Ingresa tu correo", s.errorCorreo)
        assertEquals("Ingresa tu contraseña", s.errorContrasena)
    }

    @Test fun loginConCuentaDemo() = runTest {
        vm.usarCuentaDemo()
        vm.enviar()
        assertEquals("Demo", auth.usuarioActual.first()?.nombre)
        assertNull(vm.uiState.value.errorGeneral)
    }

    @Test fun contrasenaIncorrectaMuestraErrorGeneral() {
        vm.onCorreo("demo@uas.edu.mx")
        vm.onContrasena("equivocada1")
        vm.enviar()
        assertEquals("Contraseña incorrecta", vm.uiState.value.errorGeneral)
        assertFalse(vm.uiState.value.cargando)
    }

    @Test fun registroValidaConfirmacion() {
        vm.cambiarModo(ModoAuth.REGISTRO)
        vm.onNombre("Luis Alfaro")
        vm.onCorreo("luis@uas.edu.mx")
        vm.onContrasena("segura123")
        vm.onConfirmacion("segura124")
        vm.enviar()
        assertEquals("Las contraseñas no coinciden", vm.uiState.value.errorConfirmacion)
    }

    @Test fun registroExitosoAbreSesion() = runTest {
        vm.cambiarModo(ModoAuth.REGISTRO)
        vm.onNombre("Luis Alfaro")
        vm.onCorreo("luis@uas.edu.mx")
        vm.onContrasena("segura123")
        vm.onConfirmacion("segura123")
        vm.enviar()
        assertEquals("Luis Alfaro", auth.usuarioActual.first()?.nombre)
    }

    @Test fun editarCampoLimpiaSuError() {
        vm.enviar()
        vm.onCorreo("a")
        assertNull(vm.uiState.value.errorCorreo)
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class SesionViewModelTest {
    @get:Rule val main = MainDispatcherRule()

    @Test fun sinSesionMuestraLogin() = runTest {
        val vm = SesionViewModel(FakeAuthRepository(inicial = null))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.estado.collect {} }
        assertEquals(EstadoSesion.NoAutenticado, vm.estado.value)
    }

    @Test fun conSesionEntraDirecto() = runTest {
        val vm = SesionViewModel(FakeAuthRepository())
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.estado.collect {} }
        assertTrue(vm.estado.value is EstadoSesion.Autenticado)
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class DetalleViewModelTest {
    @get:Rule val main = MainDispatcherRule()

    private val menu = listOf(prod(1, "Torta Cubana", 85, 1), prod(2, "Agua fresca", 30, 1), prod(3, "Pozole", 85, 3))
    private val estRepo = FakeEstablecimientoRepository(menu = menu)
    private val pedidos = FakePedidoRepository()
    private val scheduler = FakeScheduler()

    private fun vm(id: Long) = DetalleViewModel(
        SavedStateHandle(mapOf(DetalleViewModel.ARG_ID to id)), estRepo, pedidos, FakeAuthRepository(), scheduler
    )

    @Test fun cargaMenuDelEstablecimiento() = runTest {
        val vm = vm(1)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        assertEquals(listOf("Torta Cubana", "Agua fresca"), vm.uiState.value.menu.map { it.nombre })
        assertEquals("Cafetería de Ingeniería", vm.uiState.value.establecimiento?.nombre)
    }

    @Test fun carritoCalculaTotal() = runTest {
        val vm = vm(1)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        vm.agregar(1); vm.agregar(1); vm.agregar(2)
        assertEquals(200, vm.uiState.value.total)
        vm.quitar(1)
        assertEquals(115, vm.uiState.value.total)
    }

    @Test fun confirmarPedidoLoGuardaYProgramaSeguimiento() = runTest {
        val vm = vm(1)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        vm.agregar(1); vm.agregar(2)
        vm.confirmarPedido("Recolección en sitio", "13:30", null, "Efectivo al recoger")
        val evento = vm.eventos.first()
        assertTrue(evento is EventoDetalle.PedidoCreado)
        val p = pedidos.pedidos.value.single()
        assertEquals(115, p.total)
        assertEquals("1 x Torta Cubana, 1 x Agua fresca", p.detalle)
        assertEquals(EstadoPedido.PENDIENTE, p.estado)
        assertEquals(listOf(p.id), scheduler.programados)
        assertEquals(0, vm.uiState.value.carrito.totalPiezas)
    }

    @Test fun carritoVacioNoCreaPedido() = runTest {
        val vm = vm(1)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        vm.confirmarPedido("Recolección en sitio", "13:30", null, "Efectivo")
        assertEquals(EventoDetalle.Mensaje("Agrega al menos un producto"), vm.eventos.first())
        assertTrue(pedidos.pedidos.value.isEmpty())
    }

    @Test fun establecimientoCerradoExigeFecha() = runTest {
        val vm = vm(3) // Cafetería Central está cerrada
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        vm.agregar(3)
        vm.confirmarPedido("Recolección en sitio", "13:30", null, "Efectivo")
        val e = vm.eventos.first()
        assertTrue(e is EventoDetalle.Mensaje && e.texto.contains("cerrada"))
        vm.confirmarPedido("Recolección en sitio", "13:30", "10/12/2026", "Efectivo")
        assertTrue(vm.eventos.first() is EventoDetalle.PedidoCreado)
    }

    @Test fun calificarYFavorito() = runTest {
        val vm = vm(1)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        vm.calificar(5, "Excelente")
        assertEquals(EventoDetalle.Mensaje("¡Gracias! Tu calificación se guardó"), vm.eventos.first())
        assertEquals(5, estRepo.calificaciones.single().second)
        vm.alternarFavorito()
        assertEquals(EventoDetalle.Mensaje("Agregado a favoritos"), vm.eventos.first())
        assertTrue(vm.uiState.value.establecimiento!!.esFavorito)
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class MapaViewModelTest {
    @get:Rule val main = MainDispatcherRule()
    private val repo = FakeEstablecimientoRepository()
    private val vm by lazy { MapaViewModel(repo, FakeAuthRepository()) }

    @Test fun registrarValidoAgregaMarcadorYLoSelecciona() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        var ok = false
        vm.registrar(
            FormularioEstablecimiento(nombre = "Lonche express", direccion = "B5", categorias = setOf("Snacks"), precioMin = "20", precioMax = "70"),
            25.81, -108.98
        ) { ok = it }
        assertTrue(ok)
        val s = vm.uiState.value
        assertEquals(5, s.establecimientos.size)
        assertEquals("Lonche express", s.seleccionado?.nombre)
        assertNotNull(s.ultimoRegistradoId)
        assertEquals("«Lonche express» ya aparece en el mapa", vm.mensajes.first())
    }

    @Test fun registrarInvalidoNoGuarda() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        var ok = true
        vm.registrar(FormularioEstablecimiento(nombre = "X"), 25.81, -108.98) { ok = it }
        assertFalse(ok)
        assertEquals(4, vm.uiState.value.establecimientos.size)
    }

    @Test fun contadorDeAbiertos() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        assertEquals(3, vm.uiState.value.abiertos)
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class PedidosYPerfilViewModelTest {
    @get:Rule val main = MainDispatcherRule()

    @Test fun pedidosSeSeparanPorEstado() = runTest {
        val repo = FakePedidoRepository()
        val vm = PedidosViewModel(repo, FakeAuthRepository())
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        repo.crear(com.example.unifood.data.repository.NuevoPedido(1, 1, "A", "1 x Café", 25, "", "", null, ""))
        repo.crear(com.example.unifood.data.repository.NuevoPedido(1, 1, "A", "1 x Té", 30, "", "", null, ""))
        repo.actualizarEstado(1, EstadoPedido.LISTO)
        assertEquals(1, vm.uiState.value.activos.size)
        assertEquals(1, vm.uiState.value.historial.size)
    }

    @Test fun perfilPersisteNotificacionesYCierraSesion() = runTest {
        val prefs = FakePreferencias()
        val auth = FakeAuthRepository()
        val vm = PerfilViewModel(auth, prefs, FakePedidoRepository(), FakeEstablecimientoRepository())
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        assertTrue(vm.uiState.value.notificaciones)
        vm.setNotificaciones(false)
        assertFalse(prefs.notif.value)
        assertFalse(vm.uiState.value.notificaciones)
        vm.cerrarSesion()
        assertNull(auth.usuarioActual.first())
    }
}
