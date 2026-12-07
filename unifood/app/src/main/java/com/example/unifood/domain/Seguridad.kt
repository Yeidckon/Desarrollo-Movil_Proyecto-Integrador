package com.example.unifood.domain

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Hash de contraseñas con PBKDF2-HMAC-SHA256 y sal aleatoria por usuario.
 * La contraseña en texto plano nunca se guarda.
 */
object PasswordHasher {
    private const val ITERACIONES = 12_000
    private const val LONGITUD_BITS = 256

    fun generarSal(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.toHex()
    }

    fun hash(contrasena: String, sal: String): String {
        val spec = PBEKeySpec(contrasena.toCharArray(), sal.hexToBytes(), ITERACIONES, LONGITUD_BITS)
        val fabrica = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        return fabrica.generateSecret(spec).encoded.toHex()
    }

    /** Comparación en tiempo constante para evitar ataques de temporización. */
    fun verificar(contrasena: String, sal: String, hashGuardado: String): Boolean =
        MessageDigest.isEqual(hash(contrasena, sal).toByteArray(), hashGuardado.toByteArray())

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }

    private fun String.hexToBytes(): ByteArray =
        ByteArray(length / 2) { i -> substring(i * 2, i * 2 + 2).toInt(16).toByte() }
}

object Validaciones {
    private val REGEX_CORREO = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun correo(valor: String): String? = when {
        valor.isBlank() -> "Ingresa tu correo"
        !REGEX_CORREO.matches(valor.trim()) -> "Correo no válido"
        else -> null
    }

    fun contrasena(valor: String): String? = when {
        valor.length < 8 -> "Mínimo 8 caracteres"
        !valor.any { it.isDigit() } || !valor.any { it.isLetter() } -> "Debe incluir letras y números"
        else -> null
    }

    fun nombre(valor: String): String? = when {
        valor.trim().length < 3 -> "Ingresa tu nombre (mínimo 3 letras)"
        else -> null
    }

    fun confirmacion(contrasena: String, confirmacion: String): String? =
        if (contrasena != confirmacion) "Las contraseñas no coinciden" else null
}
