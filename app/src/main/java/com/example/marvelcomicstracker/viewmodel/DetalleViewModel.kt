package com.example.marvelcomicstracker.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.marvelcomicstracker.data.ComicRepositorio
import com.example.marvelcomicstracker.data.Contenedor
import com.example.marvelcomicstracker.data.local.EstadoLectura
import com.example.marvelcomicstracker.model.ComicDetalle
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException

data class DetalleUiState(
    val cargando: Boolean = true,
    val comic: ComicDetalle? = null,
    val error: String? = null,
    val enColeccion: Boolean = false,
    val estadoActual: EstadoLectura? = null,
    val mensaje: String? = null,
)

/**
 * Carga el detalle de un comic y permite agregarlo, quitarlo
 * o cambiar su estado de lectura.
 */
class DetalleViewModel(application: Application) : AndroidViewModel(application) {

    private val api = Contenedor.obtener(application).api
    private val comicRepositorio: ComicRepositorio = Contenedor.obtener(application).comicRepositorio

    var uiState by mutableStateOf(DetalleUiState())
        private set

    fun cargar(usuarioId: Long, comicId: Int) {
        uiState = uiState.copy(cargando = true, error = null, mensaje = null)
        viewModelScope.launch {
            val guardado = comicRepositorio.buscar(usuarioId, comicId)

            runCatching { api.obtenerComic(comicId) }
                .onSuccess { comic ->
                    uiState = uiState.copy(
                        cargando = false,
                        comic = comic,
                        enColeccion = guardado != null,
                        estadoActual = guardado?.estado,
                    )
                }
                .onFailure { fallo ->
                    if (fallo is CancellationException) throw fallo
                    uiState = uiState.copy(
                        cargando = false,
                        error = if (fallo is HttpException && fallo.code() == 429) {
                            "Se alcanzó el límite de consultas. Intenta de nuevo en un momento."
                        } else {
                            "No se pudo cargar el comic. Revisa tu internet."
                        },
                        enColeccion = guardado != null,
                        estadoActual = guardado?.estado,
                    )
                }
        }
    }

    fun agregar(usuarioId: Long) {
        val comic = uiState.comic ?: return
        viewModelScope.launch {
            val agregado = comicRepositorio.agregar(usuarioId, comic)
            uiState = if (agregado) {
                uiState.copy(
                    enColeccion = true,
                    estadoActual = EstadoLectura.PENDIENTE,
                    mensaje = "Agregado a tu coleccion.",
                )
            } else {
                uiState.copy(
                    enColeccion = true,
                    estadoActual = uiState.estadoActual ?: EstadoLectura.PENDIENTE,
                    mensaje = "Ya estaba en tu coleccion.",
                )
            }
        }
    }

    fun quitar(usuarioId: Long) {
        val comic = uiState.comic ?: return
        viewModelScope.launch {
            comicRepositorio.quitar(usuarioId, comic.id)
            uiState = uiState.copy(
                enColeccion = false,
                estadoActual = null,
                mensaje = "Quitado de tu coleccion.",
            )
        }
    }

    fun cambiarEstado(usuarioId: Long, nuevoEstado: EstadoLectura) {
        val comic = uiState.comic ?: return
        if (!uiState.enColeccion) return

        viewModelScope.launch {
            // La regla vive en el repositorio: solo cambia si ya pertenece a la coleccion.
            val cambiado = comicRepositorio.cambiarEstado(usuarioId, comic.id, nuevoEstado)
            if (cambiado) {
                uiState = uiState.copy(estadoActual = nuevoEstado)
            }
        }
    }
}
