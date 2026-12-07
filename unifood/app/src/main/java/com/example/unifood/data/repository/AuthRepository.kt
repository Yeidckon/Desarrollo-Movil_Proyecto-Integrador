package com.example.unifood.data.repository

import android.database.sqlite.SQLiteConstraintException
import com.example.unifood.data.local.UsuarioDao
import com.example.unifood.data.local.UsuarioEntity
import com.example.unifood.data.prefs.PreferenciasRepository
import com.example.unifood.domain.PasswordHasher
import com.example.unifood.domain.Resultado
import com.example.unifood.domain.Usuario
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

interface AuthRepository {
    /** Usuario con sesión activa, o null. Emite cada vez que cambia la sesión. */
    val usuarioActual: Flow<Usuario?>
    suspend fun iniciarSesion(correo: String, contrasena: String): Resultado<Usuario>
    suspend fun registrar(nombre: String, correo: String, contrasena: String): Resultado<Usuario>
    suspend fun cerrarSesion()
}

class RoomAuthRepository(
    private val usuarioDao: UsuarioDao,
    private val preferencias: PreferenciasRepository,
    private val io: CoroutineDispatcher
) : AuthRepository {

    @OptIn(ExperimentalCoroutinesApi::class)
    override val usuarioActual: Flow<Usuario?> = preferencias.usuarioSesionId.flatMapLatest { id ->
        if (id == null) flowOf(null)
        else usuarioDao.observarPorId(id).map { it?.aDominio() }
    }

    override suspend fun iniciarSesion(correo: String, contrasena: String): Resultado<Usuario> =
        withContext(io) {
            try {
                val entidad = usuarioDao.buscarPorCorreo(correo.trim().lowercase())
                    ?: return@withContext Resultado.Error("No existe una cuenta con ese correo")
                if (!PasswordHasher.verificar(contrasena, entidad.sal, entidad.hashContrasena)) {
                    return@withContext Resultado.Error("Contraseña incorrecta")
                }
                preferencias.guardarSesion(entidad.id)
                Resultado.Exito(entidad.aDominio())
            } catch (e: Exception) {
                Resultado.Error("No se pudo iniciar sesión. Intenta de nuevo.")
            }
        }

    override suspend fun registrar(nombre: String, correo: String, contrasena: String): Resultado<Usuario> =
        withContext(io) {
            try {
                val correoNormalizado = correo.trim().lowercase()
                if (usuarioDao.buscarPorCorreo(correoNormalizado) != null) {
                    return@withContext Resultado.Error("Ese correo ya está registrado")
                }
                val sal = PasswordHasher.generarSal()
                val entidad = UsuarioEntity(
                    nombre = nombre.trim(),
                    correo = correoNormalizado,
                    hashContrasena = PasswordHasher.hash(contrasena, sal),
                    sal = sal
                )
                val id = usuarioDao.insertar(entidad)
                preferencias.guardarSesion(id)
                Resultado.Exito(entidad.copy(id = id).aDominio())
            } catch (e: SQLiteConstraintException) {
                Resultado.Error("Ese correo ya está registrado")
            } catch (e: Exception) {
                Resultado.Error("No se pudo crear la cuenta. Intenta de nuevo.")
            }
        }

    override suspend fun cerrarSesion() = preferencias.guardarSesion(null)

    private fun UsuarioEntity.aDominio() = Usuario(id = id, nombre = nombre, correo = correo)
}
