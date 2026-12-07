package com.example.unifood.di

import android.content.Context
import com.example.unifood.data.local.DatosIniciales
import com.example.unifood.data.local.UnifoodDatabase
import com.example.unifood.data.prefs.DataStorePreferenciasRepository
import com.example.unifood.data.prefs.PreferenciasRepository
import com.example.unifood.data.repository.AuthRepository
import com.example.unifood.data.repository.EstablecimientoRepository
import com.example.unifood.data.repository.PedidoRepository
import com.example.unifood.data.repository.PedidoScheduler
import com.example.unifood.data.repository.RelojSistema
import com.example.unifood.data.repository.RoomAuthRepository
import com.example.unifood.data.repository.RoomEstablecimientoRepository
import com.example.unifood.data.repository.RoomPedidoRepository
import com.example.unifood.work.WorkManagerPedidoScheduler
import kotlinx.coroutines.Dispatchers

/**
 * Inyección de dependencias manual (patrón contenedor / composition root).
 * Las ViewModels reciben interfaces; en pruebas se sustituyen por implementaciones falsas.
 */
interface AppContainer {
    val preferenciasRepository: PreferenciasRepository
    val authRepository: AuthRepository
    val establecimientoRepository: EstablecimientoRepository
    val pedidoRepository: PedidoRepository
    val pedidoScheduler: PedidoScheduler
    val datosIniciales: DatosIniciales
}

class DefaultAppContainer(context: Context) : AppContainer {
    private val appContext = context.applicationContext
    private val database: UnifoodDatabase by lazy { UnifoodDatabase.obtener(appContext) }
    private val io = Dispatchers.IO

    override val preferenciasRepository: PreferenciasRepository by lazy {
        DataStorePreferenciasRepository(appContext)
    }

    override val authRepository: AuthRepository by lazy {
        RoomAuthRepository(database.usuarioDao(), preferenciasRepository, io)
    }

    override val establecimientoRepository: EstablecimientoRepository by lazy {
        RoomEstablecimientoRepository(
            database.establecimientoDao(),
            database.productoDao(),
            database.favoritoDao(),
            database.calificacionDao(),
            RelojSistema,
            io
        )
    }

    override val pedidoRepository: PedidoRepository by lazy {
        RoomPedidoRepository(database.pedidoDao(), io)
    }

    override val pedidoScheduler: PedidoScheduler by lazy { WorkManagerPedidoScheduler(appContext) }

    override val datosIniciales: DatosIniciales by lazy { DatosIniciales(database) }
}
