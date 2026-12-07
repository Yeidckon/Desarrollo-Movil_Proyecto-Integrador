package com.example.unifood.domain

/** Usuario autenticado (sin datos sensibles: el hash nunca sale de la capa de datos). */
data class Usuario(
    val id: Long,
    val nombre: String,
    val correo: String
)

/** Establecimiento ya combinado con calificaciones, favoritos y estado de apertura. */
data class Establecimiento(
    val id: Long,
    val nombre: String,
    val descripcion: String,
    val direccion: String,
    val latitud: Double,
    val longitud: Double,
    val categorias: List<String>,
    val precioMin: Int,
    val precioMax: Int,
    val horaApertura: Int,   // minutos desde medianoche
    val horaCierre: Int,     // minutos desde medianoche
    val colorArgb: Long,
    val calificacion: Double,
    val resenas: Int,
    val abierta: Boolean,
    val esFavorito: Boolean = false,
    val miCalificacion: Int? = null,
    val registradoPor: String? = null
) {
    val horarioTexto: String get() = "${Horario.formatear(horaApertura)} – ${Horario.formatear(horaCierre)}"
}

data class Producto(
    val id: Long,
    val establecimientoId: Long,
    val nombre: String,
    val descripcion: String,
    val precio: Int,
    val categoria: String,
    val calificacion: Double,
    val popular: Boolean,
    val colorArgb: Long,
    val establecimientoNombre: String = ""
)

data class Resena(
    val usuarioNombre: String,
    val estrellas: Int,
    val comentario: String,
    val fecha: Long
)

enum class EstadoPedido(val etiqueta: String, val progreso: Float) {
    PENDIENTE("Pendiente", 0.2f),
    EN_PREPARACION("En preparación", 0.6f),
    LISTO("Listo para recoger", 1f);

    fun siguiente(): EstadoPedido? = when (this) {
        PENDIENTE -> EN_PREPARACION
        EN_PREPARACION -> LISTO
        LISTO -> null
    }
}

data class Pedido(
    val id: Long,
    val establecimientoId: Long,
    val establecimientoNombre: String,
    val detalle: String,
    val total: Int,
    val entrega: String,
    val hora: String,
    val fecha: String?,
    val metodoPago: String,
    val estado: EstadoPedido,
    val creadoEn: Long
)

/** Datos capturados al registrar un establecimiento desde el mapa. */
data class NuevoEstablecimiento(
    val nombre: String,
    val descripcion: String,
    val direccion: String,
    val latitud: Double,
    val longitud: Double,
    val categorias: List<String>,
    val precioMin: Int,
    val precioMax: Int,
    val horaApertura: Int,
    val horaCierre: Int,
    val productoDestacado: String?,
    val precioProducto: Int?
)

/** Resultado de una operación que puede fallar; la UI nunca recibe excepciones. */
sealed interface Resultado<out T> {
    data class Exito<T>(val dato: T) : Resultado<T>
    data class Error(val mensaje: String) : Resultado<Nothing>
}

val CATEGORIAS = listOf("Desayuno", "Comida Mexicana", "Bebidas", "Snacks", "Saludable")
