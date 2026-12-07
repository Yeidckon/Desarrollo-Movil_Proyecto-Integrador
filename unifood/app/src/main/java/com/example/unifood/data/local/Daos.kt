package com.example.unifood.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface UsuarioDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertar(usuario: UsuarioEntity): Long

    @Query("SELECT * FROM usuarios WHERE correo = :correo LIMIT 1")
    suspend fun buscarPorCorreo(correo: String): UsuarioEntity?

    @Query("SELECT * FROM usuarios WHERE id = :id")
    fun observarPorId(id: Long): Flow<UsuarioEntity?>

    @Query("SELECT COUNT(*) FROM usuarios")
    suspend fun contar(): Int
}

@Dao
interface EstablecimientoDao {
    @Query("SELECT * FROM establecimientos ORDER BY creadoEn ASC, id ASC")
    fun observarTodos(): Flow<List<EstablecimientoEntity>>

    @Query("SELECT * FROM establecimientos WHERE id = :id")
    fun observarPorId(id: Long): Flow<EstablecimientoEntity?>

    @Insert
    suspend fun insertar(establecimiento: EstablecimientoEntity): Long

    @Query("SELECT COUNT(*) FROM establecimientos")
    suspend fun contar(): Int
}

@Dao
interface ProductoDao {
    @Insert
    suspend fun insertarTodos(productos: List<ProductoEntity>)

    @Query("SELECT * FROM productos WHERE establecimientoId = :establecimientoId ORDER BY categoria, nombre")
    fun observarMenu(establecimientoId: Long): Flow<List<ProductoEntity>>

    @Query(
        """
        SELECT p.id, p.establecimientoId, p.nombre, p.descripcion, p.precio, p.categoria,
               p.calificacion, p.popular, p.colorArgb, e.nombre AS establecimientoNombre
        FROM productos p INNER JOIN establecimientos e ON e.id = p.establecimientoId
        WHERE p.popular = 1 ORDER BY p.calificacion DESC, p.precio ASC
        """
    )
    fun observarPopulares(): Flow<List<ProductoConEstablecimiento>>
}

@Dao
interface FavoritoDao {
    @Query("SELECT establecimientoId FROM favoritos WHERE usuarioId = :usuarioId")
    fun observarIds(usuarioId: Long): Flow<List<Long>>

    @Query("SELECT EXISTS(SELECT 1 FROM favoritos WHERE usuarioId = :usuarioId AND establecimientoId = :establecimientoId)")
    suspend fun existe(usuarioId: Long, establecimientoId: Long): Boolean

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertar(favorito: FavoritoEntity)

    @Query("DELETE FROM favoritos WHERE usuarioId = :usuarioId AND establecimientoId = :establecimientoId")
    suspend fun eliminar(usuarioId: Long, establecimientoId: Long)
}

@Dao
interface CalificacionDao {
    @Upsert
    suspend fun guardar(calificacion: CalificacionEntity)

    @Query("SELECT establecimientoId, COUNT(*) AS cantidad, SUM(estrellas) AS suma FROM calificaciones GROUP BY establecimientoId")
    fun observarResumen(): Flow<List<ResumenCalificacion>>

    @Query("SELECT * FROM calificaciones WHERE establecimientoId = :establecimientoId ORDER BY fecha DESC")
    fun observarDeEstablecimiento(establecimientoId: Long): Flow<List<CalificacionEntity>>

    @Query("SELECT * FROM calificaciones WHERE usuarioId = :usuarioId")
    fun observarDeUsuario(usuarioId: Long): Flow<List<CalificacionEntity>>
}

@Dao
interface PedidoDao {
    @Insert
    suspend fun insertar(pedido: PedidoEntity): Long

    @Query("SELECT * FROM pedidos WHERE usuarioId = :usuarioId ORDER BY creadoEn DESC, id DESC")
    fun observarDeUsuario(usuarioId: Long): Flow<List<PedidoEntity>>

    @Query("SELECT * FROM pedidos WHERE id = :id")
    suspend fun obtener(id: Long): PedidoEntity?

    @Query("UPDATE pedidos SET estado = :estado WHERE id = :id")
    suspend fun actualizarEstado(id: Long, estado: String): Int
}
