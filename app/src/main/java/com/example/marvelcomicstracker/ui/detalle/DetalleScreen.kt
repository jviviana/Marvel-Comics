package com.example.marvelcomicstracker.ui.detalle

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.marvelcomicstracker.data.local.EstadoLectura
import com.example.marvelcomicstracker.ui.etiqueta
import com.example.marvelcomicstracker.ui.components.ComicCover
import com.example.marvelcomicstracker.ui.components.buildCoverUrl
import com.example.marvelcomicstracker.viewmodel.DetalleUiState
import com.example.marvelcomicstracker.viewmodel.DetalleViewModel

@Composable
fun DetalleScreen(
    usuarioId: Long,
    comicId: Int,
    onVolver: () -> Unit,
    viewModel: DetalleViewModel = viewModel(),
) {
    LaunchedEffect(comicId) {
        viewModel.cargar(usuarioId, comicId)
    }

    val estado = viewModel.uiState

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onVolver) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Volver",
                )
            }
            Text(
                text = "Detalle del comic",
                style = MaterialTheme.typography.titleLarge,
            )
        }

        when {
            estado.cargando -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }

            estado.comic == null -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = estado.error ?: "No se pudo cargar el comic.",
                        color = MaterialTheme.colorScheme.error,
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { viewModel.cargar(usuarioId, comicId) }) {
                        Text("Reintentar")
                    }
                }
            }

            else -> ContenidoComic(
                estado = estado,
                onAgregar = { viewModel.agregar(usuarioId) },
                onQuitar = { viewModel.quitar(usuarioId) },
                onCambiarEstado = { nuevo ->
                    viewModel.cambiarEstado(usuarioId, nuevo)
                },
            )
        }
    }
}

@Composable
private fun ContenidoComic(
    estado: DetalleUiState,
    onAgregar: () -> Unit,
    onQuitar: () -> Unit,
    onCambiarEstado: (EstadoLectura) -> Unit,
) {
    val comic = estado.comic ?: return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        ComicCover(
            coverUrl = buildCoverUrl(comic.cover?.path, comic.cover?.extension),
            contentDescription = comic.title,
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
                .clip(RoundedCornerShape(12.dp)),
            contentScale = ContentScale.Fit,
        )

        Spacer(Modifier.height(16.dp))

        Text(
            text = comic.title ?: "Comic sin titulo",
            style = MaterialTheme.typography.headlineSmall,
        )

        val subtitulo = listOfNotNull(
            comic.seriesName,
            comic.issueNumber?.let { "#$it" },
            comic.onSaleDate?.take(10),
        ).joinToString(" · ")
        if (subtitulo.isNotBlank()) {
            Text(
                text = subtitulo,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(Modifier.height(16.dp))

        Text("Autores", style = MaterialTheme.typography.titleSmall)
        val autores = comic.creators.orEmpty()
            .mapNotNull { it.name }
            .joinToString(", ")
            .ifBlank { "Sin informacion de autores." }
        Text(
            text = autores,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 4,
            overflow = TextOverflow.Ellipsis,
        )

        Spacer(Modifier.height(16.dp))

        Text("Descripcion", style = MaterialTheme.typography.titleSmall)
        Text(
            text = comic.description?.takeIf { it.isNotBlank() } ?: "Sin descripcion disponible.",
            style = MaterialTheme.typography.bodyMedium,
        )

        Spacer(Modifier.height(24.dp))

        if (!estado.enColeccion) {
            Button(
                onClick = onAgregar,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Agregar a mi coleccion")
            }
        } else {
            Text("Estado de lectura", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                EstadoLectura.entries.forEach { opcion ->
                    FilterChip(
                        selected = estado.estadoActual == opcion,
                        onClick = { onCambiarEstado(opcion) },
                        label = { Text(opcion.etiqueta()) },
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            OutlinedButton(
                onClick = onQuitar,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Quitar de mi coleccion")
            }
        }

        if (estado.mensaje != null) {
            Spacer(Modifier.height(12.dp))
            Text(
                text = estado.mensaje,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        Spacer(Modifier.height(24.dp))
    }
}
