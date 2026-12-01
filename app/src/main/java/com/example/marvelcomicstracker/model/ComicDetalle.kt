package com.example.marvelcomicstracker.model

// Lo que devuelve la API al pedir un cómic por id:
// https://marvel.emreparker.com/v1/issues/6482
data class ComicDetalle(
    val id: Int,
    val title: String?,
    val issueNumber: String?,
    val description: String?,
    val seriesName: String?,
    val onSaleDate: String?,
    val creators: List<Autor>?,
    val cover: Portada?,
)
