package com.example.unifood.domain

import kotlin.math.round

/** Criterios de búsqueda de la pantalla de inicio. */
data class Filtros(
    val texto: String = "",
    val abiertas: Boolean = false,
    val cerradas: Boolean = false,
    val soloFavoritos: Boolean = false,
    val categorias: Set<String> = emptySet(),
    val precioMin: Int = 0,
    val precioMax: Int = 200
)

/**
 * Función pura de filtrado (sin dependencias de Android), probada en FiltrosTest.
 * Combina los criterios con AND; las categorías se combinan con OR entre sí.
 */
fun List<Establecimiento>.filtrar(f: Filtros): List<Establecimiento> = filter { e ->
    val texto = f.texto.trim()
    val coincideTexto = texto.isEmpty() ||
        e.nombre.contains(texto, ignoreCase = true) ||
        e.categorias.any { it.contains(texto, ignoreCase = true) }
    val coincideEstado = when {
        f.abiertas && !f.cerradas -> e.abierta
        !f.abiertas && f.cerradas -> !e.abierta
        else -> true
    }
    val coincideFavorito = !f.soloFavoritos || e.esFavorito
    val coincideCategoria = f.categorias.isEmpty() || e.categorias.any { it in f.categorias }
    val coincidePrecio = e.precioMin <= f.precioMax && e.precioMax >= f.precioMin
    coincideTexto && coincideEstado && coincideFavorito && coincideCategoria && coincidePrecio
}

object Horario {
    const val MINUTOS_DIA = 24 * 60

    /** Soporta horarios que cruzan la medianoche (p. ej. 18:00 – 02:00). */
    fun estaAbierto(apertura: Int, cierre: Int, minutoActual: Int): Boolean =
        if (apertura <= cierre) minutoActual in apertura until cierre
        else minutoActual >= apertura || minutoActual < cierre

    fun formatear(minutos: Int): String = "%02d:%02d".format(minutos / 60 % 24, minutos % 60)

    /** Convierte "HH:mm" a minutos; devuelve null si el formato es inválido. */
    fun parsear(texto: String): Int? {
        val partes = texto.trim().split(":")
        if (partes.size != 2) return null
        val h = partes[0].toIntOrNull() ?: return null
        val m = partes[1].toIntOrNull() ?: return null
        if (h !in 0..23 || m !in 0..59) return null
        return h * 60 + m
    }
}

object Calificaciones {
    /** Promedio ponderado entre la calificación base (histórica) y las de usuarios. */
    fun promedio(base: Double, resenasBase: Int, sumaUsuarios: Int, cantidadUsuarios: Int): Double {
        val total = resenasBase + cantidadUsuarios
        if (total == 0) return 0.0
        val valor = (base * resenasBase + sumaUsuarios) / total
        return round(valor * 10) / 10.0
    }
}

/** Carrito inmutable: cada operación devuelve una copia (fácil de probar y de observar). */
data class Carrito(val items: Map<Long, Int> = emptyMap()) {
    fun cantidad(productoId: Long): Int = items[productoId] ?: 0
    val totalPiezas: Int get() = items.values.sum()

    fun agregar(productoId: Long): Carrito {
        val actual = cantidad(productoId)
        if (actual >= MAX_POR_PRODUCTO) return this
        return copy(items = items + (productoId to actual + 1))
    }

    fun quitar(productoId: Long): Carrito {
        val actual = cantidad(productoId)
        return when {
            actual <= 0 -> this
            actual == 1 -> copy(items = items - productoId)
            else -> copy(items = items + (productoId to actual - 1))
        }
    }

    fun total(productos: List<Producto>): Int =
        productos.sumOf { it.precio * cantidad(it.id) }

    fun detalle(productos: List<Producto>): String =
        productos.filter { cantidad(it.id) > 0 }
            .joinToString(", ") { "${cantidad(it.id)} x ${it.nombre}" }

    companion object {
        const val MAX_POR_PRODUCTO = 10
    }
}
