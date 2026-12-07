package com.example.marvelcomicstracker.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.marvelcomicstracker.data.Contenedor
import com.example.marvelcomicstracker.data.ResultadoAuth
import kotlinx.coroutines.launch

data class AuthUiState(
    val nombreUsuario: String = "",
    val contrasena: String = "",
    val cargando: Boolean = false,
    val error: String? = null,
)

/**
 * Logica compartida por las pantallas de registro e inicio de sesion.
 * Cuando el registro o el login salen bien, el repositorio guarda la sesion
 * y la app cambia sola a la pantalla principal gracias a SesionViewModel.
 */
class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val usuarioRepositorio = Contenedor.obtener(application).usuarioRepositorio

    var uiState by mutableStateOf(AuthUiState())
        private set

    fun actualizarNombre(valor: String) {
        uiState = uiState.copy(nombreUsuario = valor, error = null)
    }

    fun actualizarContrasena(valor: String) {
        uiState = uiState.copy(contrasena = valor, error = null)
    }

    fun registrar() {
        ejecutar { usuarioRepositorio.registrar(uiState.nombreUsuario, uiState.contrasena) }
    }

    fun iniciarSesion() {
        ejecutar { usuarioRepositorio.iniciarSesion(uiState.nombreUsuario, uiState.contrasena) }
    }

    private fun ejecutar(accion: suspend () -> ResultadoAuth) {
        if (uiState.cargando) return

        uiState = uiState.copy(cargando = true, error = null)
        viewModelScope.launch {
            when (val resultado = accion()) {
                is ResultadoAuth.Exito -> uiState = uiState.copy(cargando = false)
                is ResultadoAuth.Error -> uiState =
                    uiState.copy(cargando = false, error = resultado.mensaje)
            }
        }
    }
}
