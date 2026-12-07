package com.example.marvelcomicstracker.ui.coleccion

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.marvelcomicstracker.data.local.EstadoLectura
import com.example.marvelcomicstracker.ui.components.ComicCover
import com.example.marvelcomicstracker.ui.components.buildCoverUrl
import com.example.marvelcomicstracker.ui.etiqueta
import com.example.marvelcomicstracker.viewmodel.ColeccionViewModel

@Composable
fun ColeccionScreen(usuarioId: Long, viewModel: ColeccionViewModel = viewModel()) {
    LaunchedEffect(usuarioId) { viewModel.cargar(usuarioId) }
    val comics by viewModel.comics.collectAsState()
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { Text("Mi colección", style = MaterialTheme.typography.headlineMedium) }
        if (comics.isEmpty()) {
            item { Text("Agrega cómics desde el catálogo para verlos aquí.") }
        }
        items(comics, key = { it.comicId }) { comic ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ComicCover(
                            coverUrl = buildCoverUrl(comic.coverPath, comic.coverExtension),
                            contentDescription = "Portada de ${comic.titulo}",
                            modifier = Modifier.size(62.dp, 88.dp),
                        )
                        Text(comic.titulo, style = MaterialTheme.typography.titleMedium)
                    }
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        EstadoLectura.entries.forEach { opcion ->
                            FilterChip(
                                selected = comic.estado == opcion,
                                onClick = { viewModel.cambiarEstado(comic, opcion) },
                                label = { Text(opcion.etiqueta()) },
                            )
                        }
                    }
                    TextButton(onClick = { viewModel.quitar(comic) }) { Text("Quitar") }
                }
            }
        }
    }
}
