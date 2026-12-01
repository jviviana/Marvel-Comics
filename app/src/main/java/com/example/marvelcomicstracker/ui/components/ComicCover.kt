package com.example.marvelcomicstracker.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil3.compose.AsyncImage
import com.example.marvelcomicstracker.R

/**
 * Arma la URL de la portada a partir del objeto `cover` de la API
 * (`{"path": "http://i.annihil.us/...", "extension": "jpg"}`).
 * Devuelve null si falta algun dato, y entonces se muestra la portada generica.
 */
fun buildCoverUrl(path: String?, extension: String?): String? {
    if (path.isNullOrBlank() || extension.isNullOrBlank()) return null
    // Marvel usa "image_not_available" cuando el comic no tiene portada real.
    if (path.contains("image_not_available")) return null
    return "$path.$extension"
}

/**
 * Portada de un comic. Si la imagen esta cargando, falla o no existe,
 * muestra [R.drawable.cover_placeholder] y la app no se cierra.
 */
@Composable
fun ComicCover(
    coverUrl: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val placeholder = painterResource(R.drawable.cover_placeholder)
    AsyncImage(
        model = coverUrl,
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = contentScale,
        placeholder = placeholder, // mientras carga
        error = placeholder,       // si falla la descarga
        fallback = placeholder,    // si coverUrl es null
    )
}
