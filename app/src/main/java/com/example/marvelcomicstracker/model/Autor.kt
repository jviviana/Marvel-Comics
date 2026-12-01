package com.example.marvelcomicstracker.model

// Cada elemento de "creators" en el detalle:
// { "id": 30, "name": "Stan Lee", "role": "writer" }
data class Autor(
    val id: Int,
    val name: String?,
    val role: String?,
)
