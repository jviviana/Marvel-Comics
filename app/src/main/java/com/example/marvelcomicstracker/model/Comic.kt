package com.example.marvelcomicstracker.model

// Un cómic de la lista de búsqueda (cada elemento de "items").
// La búsqueda NO trae portada ni descripción: eso está en ComicDetalle.
data class Comic(
    val id: Int,
    val title: String?,
    val issueNumber: String?,
    val seriesName: String?,
    val onSaleDate: String?,
)
