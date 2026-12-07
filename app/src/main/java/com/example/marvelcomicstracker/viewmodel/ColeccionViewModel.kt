package com.example.marvelcomicstracker.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.marvelcomicstracker.data.Contenedor
import com.example.marvelcomicstracker.data.local.ComicEntity
import com.example.marvelcomicstracker.data.local.EstadoLectura
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Muestra la coleccion del usuario y permite cambiar estados o quitar comics.
 * La lista sale de Room como Flow, asi que se actualiza sola al cambiar.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ColeccionViewModel(application: Application) : AndroidViewModel(application) {

    private val comicRepositorio = Contenedor.obtener(application).comicRepositorio

    private val usuarioActual = MutableStateFlow<Long?>(null)

    val comics: StateFlow<List<ComicEntity>> = usuarioActual
        .filterNotNull()
        .flatMapLatest { usuarioId -> comicRepositorio.observarColeccion(usuarioId) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    fun cargar(usuarioId: Long) {
        usuarioActual.value = usuarioId
    }

    fun cambiarEstado(comic: ComicEntity, nuevoEstado: EstadoLectura) {
        viewModelScope.launch {
            comicRepositorio.cambiarEstado(comic.usuarioId, comic.comicId, nuevoEstado)
        }
    }

    fun quitar(comic: ComicEntity) {
        viewModelScope.launch {
            comicRepositorio.quitar(comic.usuarioId, comic.comicId)
        }
    }
}
