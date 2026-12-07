package com.example.marvelcomicstracker.ui

import com.example.marvelcomicstracker.data.local.EstadoLectura

/** Texto que se muestra en pantalla para cada estado de lectura. */
fun EstadoLectura.etiqueta(): String = when (this) {
    EstadoLectura.PENDIENTE -> "Pendiente"
    EstadoLectura.LEYENDO -> "Leyendo"
    EstadoLectura.LEIDO -> "Leído"
}
