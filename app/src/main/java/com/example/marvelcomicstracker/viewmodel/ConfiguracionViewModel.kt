package com.example.marvelcomicstracker.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.marvelcomicstracker.data.Contenedor
import com.example.marvelcomicstracker.recordatorios.ProgramadorRecordatorios
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Activa/desactiva recordatorios y permite cerrar sesion. */
class ConfiguracionViewModel(application: Application) : AndroidViewModel(application) {

    private val preferencias = Contenedor.obtener(application).preferencias
    private val usuarioRepositorio = Contenedor.obtener(application).usuarioRepositorio

    val recordatoriosActivos: StateFlow<Boolean> = preferencias.recordatoriosActivos
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false,
        )

    fun activarRecordatorios(usuarioId: Long, activos: Boolean) {
        viewModelScope.launch {
            preferencias.guardarRecordatoriosActivos(activos)
            val app = getApplication<Application>()
            if (activos) {
                ProgramadorRecordatorios.programar(app, usuarioId)
            } else {
                ProgramadorRecordatorios.cancelar(app)
            }
        }
    }

    fun cerrarSesion() {
        viewModelScope.launch {
            ProgramadorRecordatorios.cancelar(getApplication())
            usuarioRepositorio.cerrarSesion()
        }
    }
}
