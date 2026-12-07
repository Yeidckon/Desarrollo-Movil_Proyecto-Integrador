package com.example.unifood.domain

import com.example.unifood.ui.mapa.FormularioEstablecimiento
import com.example.unifood.ui.mapa.ValidadorEstablecimiento
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordHasherTest {
    @Test fun verificaLaContrasenaCorrecta() {
        val sal = PasswordHasher.generarSal()
        val hash = PasswordHasher.hash("unifood123", sal)
        assertTrue(PasswordHasher.verificar("unifood123", sal, hash))
    }

    @Test fun rechazaContrasenaIncorrecta() {
        val sal = PasswordHasher.generarSal()
        val hash = PasswordHasher.hash("unifood123", sal)
        assertFalse(PasswordHasher.verificar("unifood124", sal, hash))
    }

    @Test fun mismaContrasenaConDistintaSalProduceHashDistinto() {
        val a = PasswordHasher.hash("unifood123", PasswordHasher.generarSal())
        val b = PasswordHasher.hash("unifood123", PasswordHasher.generarSal())
        assertNotEquals(a, b)
    }

    @Test fun elHashNoContieneLaContrasena() {
        val hash = PasswordHasher.hash("unifood123", PasswordHasher.generarSal())
        assertFalse(hash.contains("unifood123"))
        assertEquals(64, hash.length) // 256 bits en hexadecimal
    }
}

class ValidacionesTest {
    @Test fun correoValido() = assertNull(Validaciones.correo("ana@uas.edu.mx"))
    @Test fun correoVacio() = assertEquals("Ingresa tu correo", Validaciones.correo(""))
    @Test fun correoSinDominio() = assertEquals("Correo no válido", Validaciones.correo("ana@uas"))
    @Test fun contrasenaCorta() = assertEquals("Mínimo 8 caracteres", Validaciones.contrasena("abc12"))
    @Test fun contrasenaSinNumeros() = assertEquals("Debe incluir letras y números", Validaciones.contrasena("abcdefgh"))
    @Test fun contrasenaValida() = assertNull(Validaciones.contrasena("unifood123"))
    @Test fun nombreCorto() = assertEquals("Ingresa tu nombre (mínimo 3 letras)", Validaciones.nombre(" A "))
    @Test fun confirmacionDistinta() = assertEquals("Las contraseñas no coinciden", Validaciones.confirmacion("a1b2c3d4", "a1b2c3d5"))
}

class ValidadorEstablecimientoTest {
    private val valido = FormularioEstablecimiento(
        nombre = "Lonche express", direccion = "Frente al B5", categorias = setOf("Snacks"),
        precioMin = "20", precioMax = "70", apertura = "08:00", cierre = "20:00"
    )

    @Test fun formularioValido() {
        val r = ValidadorEstablecimiento.validar(valido, 25.81, -108.98)
        assertTrue(r is Resultado.Exito)
        val dato = (r as Resultado.Exito).dato
        assertEquals(8 * 60, dato.horaApertura)
        assertNull(dato.productoDestacado)
    }

    @Test fun precioMinimoMayorAlMaximo() = assertError("El precio mínimo no puede ser mayor al máximo", valido.copy(precioMin = "90"))
    @Test fun sinCategorias() = assertError("Elige al menos una categoría", valido.copy(categorias = emptySet()))
    @Test fun horarioInvalido() = assertError("Horario con formato HH:mm", valido.copy(apertura = "8am"))
    @Test fun nombreCorto() = assertError("El nombre debe tener al menos 3 caracteres", valido.copy(nombre = "ab"))
    @Test fun productoSinPrecio() = assertError("Indica el precio del producto", valido.copy(producto = "Lonche"))

    private fun assertError(mensaje: String, f: FormularioEstablecimiento) {
        val r = ValidadorEstablecimiento.validar(f, 25.81, -108.98)
        assertEquals(Resultado.Error(mensaje), r)
    }
}
