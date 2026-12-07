package com.example.unifood

import android.app.Application
import com.example.unifood.di.AppContainer
import com.example.unifood.di.DefaultAppContainer
import com.example.unifood.work.Notificaciones
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.osmdroid.config.Configuration
import java.io.File

class UnifoodApp : Application() {

    lateinit var container: AppContainer
        private set

    /** Alcance de la aplicación para trabajo que no depende de ninguna pantalla. */
    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
        Notificaciones.crearCanal(this)

        // osmdroid: user-agent propio y caché de mosaicos en almacenamiento privado de la app
        Configuration.getInstance().apply {
            userAgentValue = packageName
            osmdroidBasePath = File(cacheDir, "osmdroid")
            osmdroidTileCache = File(cacheDir, "osmdroid/tiles")
        }

        applicationScope.launch { container.datosIniciales.cargarSiVacio() }
    }
}
