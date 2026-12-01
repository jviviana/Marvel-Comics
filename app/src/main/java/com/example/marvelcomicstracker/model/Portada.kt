package com.example.marvelcomicstracker.model

// El objeto "cover" del detalle:
// { "path": "http://i.annihil.us/u/prod/marvel/i/mg/d/40/5196582d03800", "extension": "jpg" }
//
// La imagen se arma uniendo los dos: path + "." + extension
// → http://i.annihil.us/u/prod/marvel/i/mg/d/40/5196582d03800.jpg
data class Portada(
    val path: String?,
    val extension: String?,
)
