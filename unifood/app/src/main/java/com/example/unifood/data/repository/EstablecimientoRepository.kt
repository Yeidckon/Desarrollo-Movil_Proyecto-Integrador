package com.example.unifood.data.repository

import com.example.unifood.data.local.CalificacionDao
import com.example.unifood.data.local.CalificacionEntity
import com.example.unifood.data.local.EstablecimientoDao
import com.example.unifood.data.local.EstablecimientoEntity
import com.example.unifood.data.local.FavoritoDao
import com.example.unifood.data.local.FavoritoEntity
import com.example.unifood.data.local.ProductoDao
import com.example.unifood.data.local.ProductoEntity
import com.example.unifood.data.local.ResumenCalificacion
import com.example.unifood.domain.Calificaciones
import com.example.unifood.domain.Establecimiento
import com.example.unifood.domain.Horario
import com.example.unifood.domain.NuevoEstablecimiento
import com.example.unifood.domain.Producto
import com.example.unifood.domain.Resena
import com.example.unifood.domain.Resultado
import com.example.unifood.domain.Usuario
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.Calendar

interface EstablecimientoRepository {
    fun observarEstablecimientos(usuarioId: Long): Flow<List<Establecimiento>>
    fun observarEstablecimiento(id: Long, usuarioId: Long): Flow<Establecimiento?>
    fun observarMenu(establecimientoId: Long): Flow<List<Producto>>
    fun observarResenas(establecimientoId: Long): Flow<List<Resena>>
    fun observarPopulares(): Flow<List<Producto>>
    fun observarCantidadCalificaciones(usuarioId: Long): Flow<Int>
    suspend fun alternarFavorito(usuarioId: Long, establecimientoId: Long): Resultado<Boolean>
    suspend fun calificar(usuario: Usuario, establecimientoId: Long, estrellas: Int, comentario: String): Resultado<Unit>
    suspend fun registrar(nuevo: NuevoEstablecimiento, usuario: Usuario): Resultado<Long>
}

/** Reloj inyectable: permite probar la lógica de apertura sin depender de la hora real. */
fun interface Reloj {
    fun minutoDelDia(): Int
}

val RelojSistema = Reloj {
    val c = Calendar.getInstance()
    c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE)
}

class RoomEstablecimientoRepository(
    private val establecimientoDao: EstablecimientoDao,
    private val productoDao: ProductoDao,
    private val favoritoDao: FavoritoDao,
    private val calificacionDao: CalificacionDao,
    private val reloj: Reloj,
    private val io: CoroutineDispatcher,
    private val intervaloRelojMs: Long = 30_000
) : EstablecimientoRepository {

    /** Emite el minuto actual cada 30 s: el estado Abierta/Cerrada se recalcula en vivo. */
    private val minutoActual: Flow<Int> = flow {
        while (true) {
            emit(reloj.minutoDelDia())
            delay(intervaloRelojMs)
        }
    }.distinctUntilChanged()

    override fun observarEstablecimientos(usuarioId: Long): Flow<List<Establecimiento>> =
        combine(
            establecimientoDao.observarTodos(),
            calificacionDao.observarResumen(),
            favoritoDao.observarIds(usuarioId),
            calificacionDao.observarDeUsuario(usuarioId),
            minutoActual
        ) { entidades, resumen, favoritos, mias, minuto ->
            val porId = resumen.associateBy { it.establecimientoId }
            val miasPorId = mias.associate { it.establecimientoId to it.estrellas }
            entidades.map { it.aDominio(porId[it.id], it.id in favoritos, miasPorId[it.id], minuto) }
        }

    override fun observarEstablecimiento(id: Long, usuarioId: Long): Flow<Establecimiento?> =
        observarEstablecimientos(usuarioId).map { lista -> lista.firstOrNull { it.id == id } }

    override fun observarMenu(establecimientoId: Long): Flow<List<Producto>> =
        productoDao.observarMenu(establecimientoId).map { lista -> lista.map { it.aDominio() } }

    override fun observarResenas(establecimientoId: Long): Flow<List<Resena>> =
        calificacionDao.observarDeEstablecimiento(establecimientoId).map { lista ->
            lista.map { Resena(it.usuarioNombre, it.estrellas, it.comentario, it.fecha) }
        }

    override fun observarPopulares(): Flow<List<Producto>> =
        productoDao.observarPopulares().map { lista ->
            lista.map {
                Producto(
                    it.id, it.establecimientoId, it.nombre, it.descripcion, it.precio,
                    it.categoria, it.calificacion, it.popular, it.colorArgb, it.establecimientoNombre
                )
            }
        }

    override fun observarCantidadCalificaciones(usuarioId: Long): Flow<Int> =
        calificacionDao.observarDeUsuario(usuarioId).map { it.size }

    override suspend fun alternarFavorito(usuarioId: Long, establecimientoId: Long): Resultado<Boolean> =
        withContext(io) {
            try {
                if (favoritoDao.existe(usuarioId, establecimientoId)) {
                    favoritoDao.eliminar(usuarioId, establecimientoId)
                    Resultado.Exito(false)
                } else {
                    favoritoDao.insertar(FavoritoEntity(usuarioId, establecimientoId))
                    Resultado.Exito(true)
                }
            } catch (e: Exception) {
                Resultado.Error("No se pudo actualizar favoritos")
            }
        }

    override suspend fun calificar(
        usuario: Usuario, establecimientoId: Long, estrellas: Int, comentario: String
    ): Resultado<Unit> = withContext(io) {
        if (estrellas !in 1..5) return@withContext Resultado.Error("Elige de 1 a 5 estrellas")
        try {
            calificacionDao.guardar(
                CalificacionEntity(
                    usuarioId = usuario.id,
                    establecimientoId = establecimientoId,
                    usuarioNombre = usuario.nombre,
                    estrellas = estrellas,
                    comentario = comentario.trim().take(280)
                )
            )
            Resultado.Exito(Unit)
        } catch (e: Exception) {
            Resultado.Error("No se pudo guardar tu calificación")
        }
    }

    override suspend fun registrar(nuevo: NuevoEstablecimiento, usuario: Usuario): Resultado<Long> =
        withContext(io) {
            try {
                val id = establecimientoDao.insertar(
                    EstablecimientoEntity(
                        nombre = nuevo.nombre.trim(),
                        descripcion = nuevo.descripcion.trim(),
                        direccion = nuevo.direccion.trim(),
                        latitud = nuevo.latitud,
                        longitud = nuevo.longitud,
                        categorias = nuevo.categorias.joinToString("|"),
                        precioMin = nuevo.precioMin,
                        precioMax = nuevo.precioMax,
                        horaApertura = nuevo.horaApertura,
                        horaCierre = nuevo.horaCierre,
                        colorArgb = COLORES[(nuevo.nombre.hashCode() and 0x7fffffff) % COLORES.size],
                        registradoPorId = usuario.id,
                        registradoPorNombre = usuario.nombre
                    )
                )
                if (!nuevo.productoDestacado.isNullOrBlank() && nuevo.precioProducto != null) {
                    productoDao.insertarTodos(
                        listOf(
                            ProductoEntity(
                                establecimientoId = id,
                                nombre = nuevo.productoDestacado.trim(),
                                descripcion = "Producto destacado",
                                precio = nuevo.precioProducto,
                                categoria = "Destacado",
                                calificacion = 0.0,
                                popular = false,
                                colorArgb = 0xFF26A69A
                            )
                        )
                    )
                }
                Resultado.Exito(id)
            } catch (e: Exception) {
                Resultado.Error("No se pudo registrar el establecimiento")
            }
        }

    private fun EstablecimientoEntity.aDominio(
        resumen: ResumenCalificacion?, favorito: Boolean, miCalificacion: Int?, minuto: Int
    ) = Establecimiento(
        id = id,
        nombre = nombre,
        descripcion = descripcion,
        direccion = direccion,
        latitud = latitud,
        longitud = longitud,
        categorias = categorias.split("|").filter { it.isNotBlank() },
        precioMin = precioMin,
        precioMax = precioMax,
        horaApertura = horaApertura,
        horaCierre = horaCierre,
        colorArgb = colorArgb,
        calificacion = Calificaciones.promedio(
            calificacionBase, resenasBase, resumen?.suma ?: 0, resumen?.cantidad ?: 0
        ),
        resenas = resenasBase + (resumen?.cantidad ?: 0),
        abierta = Horario.estaAbierto(horaApertura, horaCierre, minuto),
        esFavorito = favorito,
        miCalificacion = miCalificacion,
        registradoPor = registradoPorNombre
    )

    private fun ProductoEntity.aDominio() = Producto(
        id, establecimientoId, nombre, descripcion, precio, categoria, calificacion, popular, colorArgb
    )

    private companion object {
        val COLORES = listOf(0xFF26A69A, 0xFF7E57C2, 0xFFEF6C00, 0xFF3949AB, 0xFFC2185B, 0xFF00897B)
    }
}
