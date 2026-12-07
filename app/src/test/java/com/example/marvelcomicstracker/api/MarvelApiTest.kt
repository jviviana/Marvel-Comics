package com.example.marvelcomicstracker.api

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

// Esta prueba SÍ usa internet: le pide datos reales a la API.
// Si no hay conexión o la API está caída, falla (aunque nuestro código esté bien).
class MarvelApiTest {

    private val api = RetrofitCliente.api

    @Test
    fun buscar_spider_man() = runBlocking {
        val resultado = api.buscarComics("spider-man")

        println("Encontrados: ${resultado.count}")
        resultado.items?.take(3)?.forEach { println("  ${it.id} - ${it.title}") }

        assertTrue(resultado.items!!.isNotEmpty())
    }

    @Test
    fun obtener_comic_6482() = runBlocking {
        val comic = api.obtenerComic(6482)

        println("Título: ${comic.title}")
        println("Autores: ${comic.creators?.map { it.name }}")
        println("Portada: ${comic.cover?.path}.${comic.cover?.extension}")

        assertEquals(6482, comic.id)
        assertNotNull(comic.cover)
    }
}
