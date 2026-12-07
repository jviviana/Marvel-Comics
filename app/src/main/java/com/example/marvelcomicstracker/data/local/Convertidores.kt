package com.example.marvelcomicstracker.data.local

import androidx.room.TypeConverter

/**
 * Room no sabe guardar un enum directamente: estas funciones convierten
 * [EstadoLectura] a texto al guardar y de vuelta al leer.
 */
class Convertidores {

    @TypeConverter
    fun estadoATexto(estado: EstadoLectura): String = estado.name

    @TypeConverter
    fun textoAEstado(texto: String): EstadoLectura =
        runCatching { EstadoLectura.valueOf(texto) }.getOrDefault(EstadoLectura.PENDIENTE)
}
