package com.example.marvelcomicstracker.security

import java.security.MessageDigest
import java.security.SecureRandom

/**
 * Convierte una contrasena en un hash con "salt" para no guardarla en texto plano.
 *
 * - El "salt" es un valor aleatorio distinto para cada usuario.
 * - Se repite el hash muchas veces para que adivinarla sea mas lento.
 *
 * No usamos Base64 de Android para que este codigo tambien funcione en los tests
 * del PC (JVM); por eso guardamos salt y hash como texto hexadecimal.
 */
object PasswordHasher {

    private const val ITERACIONES = 10_000
    private const val TAMANO_SALT = 16
    private const val ALGORITMO = "SHA-256"

    fun generarSalt(): String {
        val bytes = ByteArray(TAMANO_SALT)
        SecureRandom().nextBytes(bytes)
        return aHexadecimal(bytes)
    }

    fun hash(contrasena: String, saltHexadecimal: String): String {
        val digest = MessageDigest.getInstance(ALGORITMO)
        var actual = saltHexadecimal.toByteArray(Charsets.UTF_8) +
            contrasena.toByteArray(Charsets.UTF_8)

        repeat(ITERACIONES) {
            digest.reset()
            actual = digest.digest(actual)
        }

        return aHexadecimal(actual)

    }

    fun verificar(contrasena: String, saltHexadecimal: String, hashEsperado: String): Boolean =
        hash(contrasena, saltHexadecimal) == hashEsperado

    private fun aHexadecimal(bytes: ByteArray): String {
        val salida = StringBuilder(bytes.size * 2)
        for (b in bytes) {
            val valor = b.toInt() and 0xFF
            salida.append(HEX[valor ushr 4])
            salida.append(HEX[valor and 0x0F])
        }
        return salida.toString()
    }

    private const val HEX = "0123456789abcdef"
}
