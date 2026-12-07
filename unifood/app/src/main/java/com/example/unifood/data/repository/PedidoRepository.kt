package com.example.unifood.data.repository

import com.example.unifood.data.local.PedidoDao
import com.example.unifood.data.local.PedidoEntity
import com.example.unifood.domain.EstadoPedido
import com.example.unifood.domain.Pedido
import com.example.unifood.domain.Resultado
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

data class NuevoPedido(
    val usuarioId: Long,
    val establecimientoId: Long,
    val establecimientoNombre: String,
    val detalle: String,
    val total: Int,
    val entrega: String,
    val hora: String,
    val fecha: String?,
    val metodoPago: String
)

interface PedidoRepository {
    fun observarPedidos(usuarioId: Long): Flow<List<Pedido>>
    suspend fun crear(pedido: NuevoPedido): Resultado<Long>
    suspend fun obtener(id: Long): Pedido?
    suspend fun actualizarEstado(id: Long, estado: EstadoPedido): Boolean
}

/** Programa el seguimiento del pedido en segundo plano (implementado con WorkManager). */
fun interface PedidoScheduler {
    fun programarSeguimiento(pedidoId: Long)
}

class RoomPedidoRepository(
    private val pedidoDao: PedidoDao,
    private val io: CoroutineDispatcher
) : PedidoRepository {

    override fun observarPedidos(usuarioId: Long): Flow<List<Pedido>> =
        pedidoDao.observarDeUsuario(usuarioId).map { lista -> lista.map { it.aDominio() } }

    override suspend fun crear(pedido: NuevoPedido): Resultado<Long> = withContext(io) {
        if (pedido.total <= 0 || pedido.detalle.isBlank()) {
            return@withContext Resultado.Error("El carrito está vacío")
        }
        try {
            val id = pedidoDao.insertar(
                PedidoEntity(
                    usuarioId = pedido.usuarioId,
                    establecimientoId = pedido.establecimientoId,
                    establecimientoNombre = pedido.establecimientoNombre,
                    detalle = pedido.detalle,
                    total = pedido.total,
                    entrega = pedido.entrega,
                    hora = pedido.hora,
                    fecha = pedido.fecha,
                    metodoPago = pedido.metodoPago
                )
            )
            Resultado.Exito(id)
        } catch (e: Exception) {
            Resultado.Error("No se pudo registrar el pedido")
        }
    }

    override suspend fun obtener(id: Long): Pedido? = withContext(io) { pedidoDao.obtener(id)?.aDominio() }

    override suspend fun actualizarEstado(id: Long, estado: EstadoPedido): Boolean =
        withContext(io) { pedidoDao.actualizarEstado(id, estado.name) > 0 }

    private fun PedidoEntity.aDominio() = Pedido(
        id = id,
        establecimientoId = establecimientoId,
        establecimientoNombre = establecimientoNombre,
        detalle = detalle,
        total = total,
        entrega = entrega,
        hora = hora,
        fecha = fecha,
        metodoPago = metodoPago,
        estado = runCatching { EstadoPedido.valueOf(estado) }.getOrDefault(EstadoPedido.PENDIENTE),
        creadoEn = creadoEn
    )
}
