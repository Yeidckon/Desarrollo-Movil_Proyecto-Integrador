package com.example.unifood.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "usuarios", indices = [Index(value = ["correo"], unique = true)])
data class UsuarioEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String,
    val correo: String,
    val hashContrasena: String,
    val sal: String,
    val creadoEn: Long = System.currentTimeMillis()
)

@Entity(tableName = "establecimientos")
data class EstablecimientoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String,
    val descripcion: String,
    val direccion: String,
    val latitud: Double,
    val longitud: Double,
    val categorias: String,            // separadas por "|"
    val precioMin: Int,
    val precioMax: Int,
    val horaApertura: Int,
    val horaCierre: Int,
    val colorArgb: Long,
    val calificacionBase: Double = 0.0,
    val resenasBase: Int = 0,
    val registradoPorId: Long? = null,
    val registradoPorNombre: String? = null,
    val creadoEn: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "productos",
    foreignKeys = [ForeignKey(
        entity = EstablecimientoEntity::class,
        parentColumns = ["id"],
        childColumns = ["establecimientoId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("establecimientoId")]
)
data class ProductoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val establecimientoId: Long,
    val nombre: String,
    val descripcion: String,
    val precio: Int,
    val categoria: String,
    val calificacion: Double,
    val popular: Boolean,
    val colorArgb: Long
)

@Entity(tableName = "favoritos", primaryKeys = ["usuarioId", "establecimientoId"])
data class FavoritoEntity(
    val usuarioId: Long,
    val establecimientoId: Long,
    val creadoEn: Long = System.currentTimeMillis()
)

@Entity(tableName = "calificaciones", primaryKeys = ["usuarioId", "establecimientoId"])
data class CalificacionEntity(
    val usuarioId: Long,
    val establecimientoId: Long,
    val usuarioNombre: String,
    val estrellas: Int,
    val comentario: String,
    val fecha: Long = System.currentTimeMillis()
)

@Entity(tableName = "pedidos", indices = [Index("usuarioId")])
data class PedidoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val usuarioId: Long,
    val establecimientoId: Long,
    val establecimientoNombre: String,
    val detalle: String,
    val total: Int,
    val entrega: String,
    val hora: String,
    val fecha: String?,
    val metodoPago: String,
    val estado: String = "PENDIENTE",
    val creadoEn: Long = System.currentTimeMillis()
)

/** Proyección de la consulta agregada de calificaciones. */
data class ResumenCalificacion(
    val establecimientoId: Long,
    val cantidad: Int,
    val suma: Int
)

/** Proyección de producto con el nombre de su establecimiento (JOIN). */
data class ProductoConEstablecimiento(
    val id: Long,
    val establecimientoId: Long,
    val nombre: String,
    val descripcion: String,
    val precio: Int,
    val categoria: String,
    val calificacion: Double,
    val popular: Boolean,
    val colorArgb: Long,
    val establecimientoNombre: String
)
