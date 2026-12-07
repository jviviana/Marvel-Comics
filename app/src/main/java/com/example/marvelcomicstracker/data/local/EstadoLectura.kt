package com.example.marvelcomicstracker.data.local

/**
 * Estados posibles de un comic dentro de la coleccion de un usuario.
 * Se guarda en Room como texto (ver [Convertidores]).
 */
enum class EstadoLectura {
    PENDIENTE,
    LEYENDO,
    LEIDO,
}
