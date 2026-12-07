package com.example.marvelcomicstracker.data

import com.example.marvelcomicstracker.data.local.UsuarioDao
import com.example.marvelcomicstracker.data.local.UsuarioEntity
import com.example.marvelcomicstracker.data.prefs.PreferenciasApp
import com.example.marvelcomicstracker.security.PasswordHasher

/** Resultado de un registro o de un inicio de sesion. */
sealed interface ResultadoAuth {
    data class Exito(val usuarioId: Long, val nombreUsuario: String) : ResultadoAuth
    data class Error(val mensaje: String) : ResultadoAuth
}

/**
 * Reglas de las cuentas locales:
 * - el nombre de usuario no se repite,
 * - la contrasena se guarda como hash (nunca en texto plano),
 * - al entrar se guarda la sesion para no volver a pedir login.
 */
class UsuarioRepositorio(
    private val usuarioDao: UsuarioDao,
    private val preferencias: PreferenciasApp,
) {

    suspend fun registrar(nombreUsuario: String, contrasena: String): ResultadoAuth {
        val nombre = nombreUsuario.trim()

        if (nombre.length < 3) {
            return ResultadoAuth.Error("El usuario debe tener al menos 3 caracteres.")
        }
        if (contrasena.length < 4) {
            return ResultadoAuth.Error("La contrasena debe tener al menos 4 caracteres.")
        }
        if (usuarioDao.buscarPorNombre(nombre) != null) {
            return ResultadoAuth.Error("Ese usuario ya existe.")
        }

        val salt = PasswordHasher.generarSalt()
        val hash = PasswordHasher.hash(contrasena, salt)

        val id = try {
            usuarioDao.insertar(
                UsuarioEntity(
                    nombreUsuario = nombre,
                    hashContrasena = hash,
                    salt = salt,
                ),
            )
        } catch (e: Exception) {
            // Por si dos registros con el mismo nombre ocurren casi al mismo tiempo.
            return ResultadoAuth.Error("Ese usuario ya existe.")
        }

        preferencias.guardarSesion(id)
        return ResultadoAuth.Exito(id, nombre)
    }

    suspend fun iniciarSesion(nombreUsuario: String, contrasena: String): ResultadoAuth {
        val usuario = usuarioDao.buscarPorNombre(nombreUsuario.trim())
            ?: return ResultadoAuth.Error("Usuario o contrasena incorrectos.")

        val coincide = PasswordHasher.verificar(contrasena, usuario.salt, usuario.hashContrasena)
        if (!coincide) {
            return ResultadoAuth.Error("Usuario o contrasena incorrectos.")
        }

        preferencias.guardarSesion(usuario.id)
        return ResultadoAuth.Exito(usuario.id, usuario.nombreUsuario)
    }

    suspend fun cerrarSesion() {
        preferencias.cerrarSesion()
    }
}
