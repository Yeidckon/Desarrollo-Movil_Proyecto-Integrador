package com.example.unifood.domain

import com.example.unifood.util.DATOS_CAMPUS
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Casos T-01 a T-10 del plan de pruebas (lógica de filtrado de la pantalla de inicio). */
class FiltrosTest {

    private fun nombres(f: Filtros) = DATOS_CAMPUS.filtrar(f).map { it.nombre }

    @Test fun t01_busquedaPorNombre() =
        assertEquals(listOf("Cafetería Central"), nombres(Filtros(texto = "central")))

    @Test fun t02_busquedaIgnoraMayusculas() =
        assertEquals(listOf("Cafetería de Ciencias"), nombres(Filtros(texto = "CIENCIAS")))

    @Test fun t02b_busquedaPorCategoria() =
        assertEquals(listOf("Snack Derecho"), nombres(Filtros(texto = "snacks")))

    @Test fun t03_soloAbiertas() =
        assertEquals(listOf("Cafetería de Ingeniería", "Cafetería de Ciencias", "Snack Derecho"), nombres(Filtros(abiertas = true)))

    @Test fun t04_soloCerradas() =
        assertEquals(listOf("Cafetería Central"), nombres(Filtros(cerradas = true)))

    @Test fun t05_abiertasYCerradasDevuelveTodas() =
        assertEquals(4, nombres(Filtros(abiertas = true, cerradas = true)).size)

    @Test fun t06_categoriaBebidas() =
        assertEquals(listOf("Cafetería de Ciencias", "Cafetería Central"), nombres(Filtros(categorias = setOf("Bebidas"))))

    @Test fun t07_dosCategoriasSeCombinanConOr() =
        assertEquals(4, nombres(Filtros(categorias = setOf("Desayuno", "Bebidas"))).size)

    @Test fun t08_rangoDePrecio() =
        assertEquals(listOf("Cafetería de Ciencias"), nombres(Filtros(precioMin = 20, precioMax = 29)))

    @Test fun t09_combinacionDeCriterios() =
        assertEquals(listOf("Snack Derecho"), nombres(Filtros(texto = "derecho", abiertas = true, categorias = setOf("Desayuno"))))

    @Test fun t10_sinCoincidencias() =
        assertTrue(nombres(Filtros(texto = "xyz")).isEmpty())

    @Test fun soloFavoritos() {
        val datos = DATOS_CAMPUS.mapIndexed { i, e -> e.copy(esFavorito = i == 2) }
        assertEquals(listOf("Cafetería Central"), datos.filtrar(Filtros(soloFavoritos = true)).map { it.nombre })
    }

    @Test fun textoConEspaciosSeRecorta() =
        assertEquals(listOf("Cafetería Central"), nombres(Filtros(texto = "  central  ")))
}
