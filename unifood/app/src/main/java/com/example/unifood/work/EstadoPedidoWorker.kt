package com.example.unifood.work

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.unifood.MainActivity
import com.example.unifood.R
import com.example.unifood.UnifoodApp
import com.example.unifood.data.repository.PedidoScheduler
import com.example.unifood.domain.EstadoPedido
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

/**
 * Avanza el estado de un pedido (PENDIENTE → EN_PREPARACION → LISTO) en segundo plano.
 * WorkManager garantiza la ejecución aunque la app se cierre o el dispositivo se reinicie.
 */
class EstadoPedidoWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val pedidoId = inputData.getLong(CLAVE_PEDIDO, -1)
        val estado = inputData.getString(CLAVE_ESTADO)
            ?.let { runCatching { EstadoPedido.valueOf(it) }.getOrNull() }
        if (pedidoId < 0 || estado == null) return Result.failure()

        val container = (applicationContext as UnifoodApp).container
        return try {
            val actualizado = container.pedidoRepository.actualizarEstado(pedidoId, estado)
            if (!actualizado) return Result.failure()
            if (container.preferenciasRepository.notificaciones.first()) {
                val pedido = container.pedidoRepository.obtener(pedidoId)
                Notificaciones.mostrar(
                    applicationContext,
                    pedidoId.toInt(),
                    "Pedido #$pedidoId: ${estado.etiqueta}",
                    pedido?.let { "${it.establecimientoNombre} · ${it.detalle}" } ?: ""
                )
            }
            Result.success()
        } catch (e: Exception) {
            if (runAttemptCount < 3) Result.retry() else Result.failure()
        }
    }

    companion object {
        const val CLAVE_PEDIDO = "pedidoId"
        const val CLAVE_ESTADO = "estado"
    }
}

class WorkManagerPedidoScheduler(
    private val context: Context,
    private val segundosPreparacion: Long = 15,
    private val segundosListo: Long = 30
) : PedidoScheduler {

    override fun programarSeguimiento(pedidoId: Long) {
        fun solicitud(estado: EstadoPedido, segundos: Long) =
            OneTimeWorkRequestBuilder<EstadoPedidoWorker>()
                .setInitialDelay(segundos, TimeUnit.SECONDS)
                .setInputData(
                    workDataOf(
                        EstadoPedidoWorker.CLAVE_PEDIDO to pedidoId,
                        EstadoPedidoWorker.CLAVE_ESTADO to estado.name
                    )
                )
                .addTag("seguimiento_pedido")
                .build()

        WorkManager.getInstance(context)
            .beginUniqueWork("pedido_$pedidoId", ExistingWorkPolicy.KEEP, solicitud(EstadoPedido.EN_PREPARACION, segundosPreparacion))
            .then(solicitud(EstadoPedido.LISTO, segundosListo))
            .enqueue()
    }
}

object Notificaciones {
    const val CANAL_PEDIDOS = "pedidos"

    fun crearCanal(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(
                CANAL_PEDIDOS, "Estado de pedidos", NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = "Avisos cuando tu pedido cambia de estado" }
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(canal)
        }
    }

    fun mostrar(context: Context, id: Int, titulo: String, texto: String) {
        val permitido = Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        if (!permitido) return

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pending = PendingIntent.getActivity(
            context, id, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val notificacion = NotificationCompat.Builder(context, CANAL_PEDIDOS)
            .setSmallIcon(R.drawable.ic_notificacion)
            .setContentTitle(titulo)
            .setContentText(texto)
            .setStyle(NotificationCompat.BigTextStyle().bigText(texto))
            .setContentIntent(pending)
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(id, notificacion)
        } catch (e: SecurityException) {
            // El usuario revocó el permiso entre la comprobación y el aviso: se ignora.
        }
    }
}
