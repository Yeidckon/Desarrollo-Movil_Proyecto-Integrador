package com.example.unifood.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

interface PreferenciasRepository {
    val usuarioSesionId: Flow<Long?>
    val notificaciones: Flow<Boolean>
    suspend fun guardarSesion(usuarioId: Long?)
    suspend fun setNotificaciones(activas: Boolean)
}

private val Context.dataStore by preferencesDataStore(name = "ajustes_unifood")

/** Preferencias clave-valor asíncronas con Jetpack DataStore (reemplazo de SharedPreferences). */
class DataStorePreferenciasRepository(private val context: Context) : PreferenciasRepository {

    private val datos = context.dataStore.data.catch { e ->
        // Un archivo corrupto no debe tumbar la app: se emiten valores por defecto.
        if (e is IOException) emit(emptyPreferences()) else throw e
    }

    override val usuarioSesionId: Flow<Long?> = datos.map { it[SESION] }

    override val notificaciones: Flow<Boolean> = datos.map { it[NOTIFICACIONES] ?: true }

    override suspend fun guardarSesion(usuarioId: Long?) {
        context.dataStore.edit {
            if (usuarioId == null) it.remove(SESION) else it[SESION] = usuarioId
        }
    }

    override suspend fun setNotificaciones(activas: Boolean) {
        context.dataStore.edit { it[NOTIFICACIONES] = activas }
    }

    private companion object {
        val SESION = longPreferencesKey("usuario_sesion_id")
        val NOTIFICACIONES = booleanPreferencesKey("notificaciones")
    }
}
