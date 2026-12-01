package com.example.marvelcomicstracker.model

import com.example.marvelcomicstracker.ui.components.buildCoverUrl
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

// Comprueba que Gson convierte el JSON de la API en nuestras clases.
// El JSON está copiado de la respuesta real (recortado).
class ModelTest {

    private val gson = Gson()

    @Test
    fun leer_busqueda() {
        val json = """
            {"query":"spider-man","count":50,"items":[
              {"id":6482,"title":"The Amazing Spider-Man (1963) #1","issueNumber":"1",
               "seriesName":"The Amazing Spider-Man (1963 - 1998)","onSaleDate":"1963-03-01T00:00:00+0000"}
            ]}
        """

        val resultado = gson.fromJson(json, ResultadoBusqueda::class.java)

        assertEquals(50, resultado.count)
        assertEquals(6482, resultado.items!![0].id)
        assertEquals("The Amazing Spider-Man (1963) #1", resultado.items!![0].title)
    }

    @Test
    fun leer_detalle() {
        val json = """
            {"id":6482,"title":"The Amazing Spider-Man (1963) #1",
             "description":"The FIRST issue of Amazing Spider-Man!",
             "creators":[{"id":30,"name":"Stan Lee","role":"writer"}],
             "cover":{"path":"http://i.annihil.us/u/prod/marvel/i/mg/d/40/5196582d03800","extension":"jpg"}}
        """

        val detalle = gson.fromJson(json, ComicDetalle::class.java)

        assertEquals("Stan Lee", detalle.creators!![0].name)
        assertEquals(
            "http://i.annihil.us/u/prod/marvel/i/mg/d/40/5196582d03800.jpg",
            buildCoverUrl(detalle.cover?.path, detalle.cover?.extension),
        )
    }

    @Test
    fun comic_sin_portada_no_rompe() {
        val json = """{"id":1,"title":"Sin datos"}"""

        val detalle = gson.fromJson(json, ComicDetalle::class.java)

        assertNull(detalle.cover)
        assertNull(detalle.description)
    }
}
