package com.example.marvelcomicstracker.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.marvelcomicstracker.api.MarvelApi
import com.example.marvelcomicstracker.data.Contenedor
import com.example.marvelcomicstracker.model.Comic
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException

data class CatalogoUiState(
    val texto: String = "",
    val buscando: Boolean = false,
    val comics: List<Comic> = emptyList(),
    val buscado: Boolean = false,
    val error: String? = null,
)

/** Busca comics en la API y expone los resultados a la pantalla de catalogo. */
class CatalogoViewModel(application: Application) : AndroidViewModel(application) {

    private val api: MarvelApi = Contenedor.obtener(application).api

    var uiState by mutableStateOf(CatalogoUiState())
        private set

    fun actualizarTexto(valor: String) {
        uiState = uiState.copy(texto = valor, error = null)
    }

    fun buscar() {
        val consulta = uiState.texto.trim()
        if (consulta.isEmpty() || uiState.buscando) return

        uiState = uiState.copy(buscando = true, error = null)
        viewModelScope.launch {
            runCatching { api.buscarComics(consulta) }
                .onSuccess { resultado ->
                    uiState = uiState.copy(
                        buscando = false,
                        comics = resultado.items.orEmpty(),
                        buscado = true,
                    )
                }
                .onFailure { fallo ->
                    if (fallo is CancellationException) throw fallo
                    uiState = uiState.copy(
                        buscando = false,
                        buscado = true,
                        error = if (fallo is HttpException && fallo.code() == 429) {
                            "Se alcanzó el límite de consultas. Intenta de nuevo en un momento."
                        } else {
                            "No se pudo conectar con la API. Revisa tu internet."
                        },
                    )
                }
        }
    }
}
