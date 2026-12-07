package com.example.unifood.domain

import com.example.unifood.util.prod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CarritoTest {
    private val torta = prod(1, "Torta Cubana", 85)
    private val agua = prod(2, "Agua fresca", 30)

    @Test fun t11_totalEsPrecioPorCantidad() {
        val c = Carrito().agregar(1).agregar(1).agregar(1)
        assertEquals(255, c.total(listOf(torta, agua)))
    }

    @Test fun totalConVariosProductos() {
        val c = Carrito().agregar(1).agregar(2).agregar(2)
        assertEquals(85 + 60, c.total(listOf(torta, agua)))
        assertEquals(3, c.totalPiezas)
    }

    @Test fun t12_noSuperaElMaximo() {
        var c = Carrito()
        repeat(15) { c = c.agregar(1) }
        assertEquals(Carrito.MAX_POR_PRODUCTO, c.cantidad(1))
    }

    @Test fun t12b_quitarNoBajaDeCero() {
        val c = Carrito().quitar(1)
        assertEquals(0, c.cantidad(1))
        assertTrue(c.items.isEmpty())
    }

    @Test fun quitarUltimaPiezaEliminaElProducto() {
        val c = Carrito().agregar(1).quitar(1)
        assertFalse(c.items.containsKey(1))
    }

    @Test fun detalleLegible() {
        val c = Carrito().agregar(1).agregar(1).agregar(2)
        assertEquals("2 x Torta Cubana, 1 x Agua fresca", c.detalle(listOf(torta, agua)))
    }

    @Test fun carritoEsInmutable() {
        val original = Carrito()
        original.agregar(1)
        assertEquals(0, original.totalPiezas)
    }
}

class HorarioTest {
    @Test fun abiertoDentroDelHorario() = assertTrue(Horario.estaAbierto(7 * 60, 20 * 60, 12 * 60))
    @Test fun cerradoAntesDeAbrir() = assertFalse(Horario.estaAbierto(7 * 60, 20 * 60, 6 * 60 + 59))
    @Test fun cerradoALaHoraDeCierre() = assertFalse(Horario.estaAbierto(7 * 60, 20 * 60, 20 * 60))
    @Test fun horarioQueCruzaMedianoche() {
        assertTrue(Horario.estaAbierto(18 * 60, 2 * 60, 23 * 60))
        assertTrue(Horario.estaAbierto(18 * 60, 2 * 60, 60))
        assertFalse(Horario.estaAbierto(18 * 60, 2 * 60, 12 * 60))
    }
    @Test fun formatear() = assertEquals("07:05", Horario.formatear(7 * 60 + 5))
    @Test fun parsearValido() = assertEquals(8 * 60 + 30, Horario.parsear("08:30"))
    @Test fun parsearInvalido() {
        assertNull(Horario.parsear("25:00"))
        assertNull(Horario.parsear("8h"))
        assertNull(Horario.parsear("10:75"))
    }
}

class CalificacionesTest {
    @Test fun sinCalificacionesDeUsuariosConservaLaBase() =
        assertEquals(4.5, Calificaciones.promedio(4.5, 18, 0, 0), 0.0)

    @Test fun promedioPonderado() =
        // (4.5*18 + 4) / 19 = 4.47 → 4.5
        assertEquals(4.5, Calificaciones.promedio(4.5, 18, 4, 1), 0.0)

    @Test fun establecimientoNuevoSinBase() =
        assertEquals(3.0, Calificaciones.promedio(0.0, 0, 6, 2), 0.0)

    @Test fun sinNingunaResenaDevuelveCero() =
        assertEquals(0.0, Calificaciones.promedio(0.0, 0, 0, 0), 0.0)
}

class EstadoPedidoTest {
    @Test fun secuenciaDeEstados() {
        assertEquals(EstadoPedido.EN_PREPARACION, EstadoPedido.PENDIENTE.siguiente())
        assertEquals(EstadoPedido.LISTO, EstadoPedido.EN_PREPARACION.siguiente())
        assertNull(EstadoPedido.LISTO.siguiente())
    }
}
