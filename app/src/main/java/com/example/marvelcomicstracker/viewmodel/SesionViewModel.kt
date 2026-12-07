package com.example.marvelcomicstracker.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.marvelcomicstracker.data.Contenedor
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Indica si hay una sesion iniciada y quien es el usuario. */
sealed interface EstadoSesion {
    data object Cargando : EstadoSesion
    data object SinSesion : EstadoSesion
    data class Activa(val usuarioId: Long) : EstadoSesion
}

/**
 * Observa la sesion guardada con DataStore.
 * Asi, al reabrir la app, el usuario entra directo sin volver a escribir la contrasena.
 */
class SesionViewModel(application: Application) : AndroidViewModel(application) {

    private val preferencias = Contenedor.obtener(application).preferencias

    val estado: StateFlow<EstadoSesion> = preferencias.usuarioId
        .map { id ->
            if (id == null) EstadoSesion.SinSesion else EstadoSesion.Activa(id)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = EstadoSesion.Cargando,
        )
}
