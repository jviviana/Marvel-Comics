package com.example.marvelcomicstracker.model

// Lo que devuelve la API al buscar:
// https://marvel.emreparker.com/v1/search/issues?q=spider-man
//
// { "query": "spider-man", "items": [ ...comics... ], "count": 50 }
data class ResultadoBusqueda(
    val query: String?,
    val items: List<Comic>?,
    val count: Int?,
)
