package com.example.unifood.data

import android.database.sqlite.SQLiteConstraintException
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.unifood.data.local.CalificacionEntity
import com.example.unifood.data.local.DatosIniciales
import com.example.unifood.data.local.FavoritoEntity
import com.example.unifood.data.local.PedidoEntity
import com.example.unifood.data.local.UnifoodDatabase
import com.example.unifood.data.local.UsuarioEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Pruebas instrumentadas de Room sobre una base de datos en memoria (SQLite real del dispositivo). */
@RunWith(AndroidJUnit4::class)
class UnifoodDatabaseTest {
    private lateinit var db: UnifoodDatabase

    @Before fun crear() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), UnifoodDatabase::class.java).build()
    }

    @After fun cerrar() = db.close()

    @Test fun datosInicialesCargaUnaSolaVez() = runTest {
        DatosIniciales(db).cargarSiVacio()
        DatosIniciales(db).cargarSiVacio()
        assertEquals(1, db.usuarioDao().contar())
        assertEquals(4, db.establecimientoDao().contar())
        assertTrue(db.productoDao().observarMenu(1).first().isNotEmpty())
        assertTrue(db.productoDao().observarPopulares().first().isNotEmpty())
    }

    @Test(expected = SQLiteConstraintException::class)
    fun correoDuplicadoSeRechaza() = runTest {
        val u = UsuarioEntity(nombre = "Ana", correo = "ana@uas.edu.mx", hashContrasena = "h", sal = "s")
        db.usuarioDao().insertar(u)
        db.usuarioDao().insertar(u.copy(nombre = "Otra"))
    }

    @Test fun favoritosSeAgreganYEliminan() = runTest {
        DatosIniciales(db).cargarSiVacio()
        db.favoritoDao().insertar(FavoritoEntity(1, 2))
        db.favoritoDao().insertar(FavoritoEntity(1, 2)) // IGNORE: no duplica
        assertEquals(listOf(2L), db.favoritoDao().observarIds(1).first())
        db.favoritoDao().eliminar(1, 2)
        assertFalse(db.favoritoDao().existe(1, 2))
    }

    @Test fun calificarDosVecesActualizaLaMisma() = runTest {
        DatosIniciales(db).cargarSiVacio()
        db.calificacionDao().guardar(CalificacionEntity(1, 3, "Demo", 2, "Regular"))
        db.calificacionDao().guardar(CalificacionEntity(1, 3, "Demo", 5, "Mejoró"))
        val resumen = db.calificacionDao().observarResumen().first().single()
        assertEquals(1, resumen.cantidad)
        assertEquals(5, resumen.suma)
    }

    @Test fun pedidoCambiaDeEstado() = runTest {
        DatosIniciales(db).cargarSiVacio()
        val id = db.pedidoDao().insertar(
            PedidoEntity(usuarioId = 1, establecimientoId = 1, establecimientoNombre = "Cafetería de Ingeniería",
                detalle = "1 x Café", total = 25, entrega = "Recolección en sitio", hora = "10:00", fecha = null, metodoPago = "Efectivo")
        )
        assertEquals(1, db.pedidoDao().actualizarEstado(id, "LISTO"))
        assertEquals("LISTO", db.pedidoDao().obtener(id)?.estado)
        assertEquals(1, db.pedidoDao().observarDeUsuario(1).first().size)
    }
}
