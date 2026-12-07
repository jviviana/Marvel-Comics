package com.example.marvelcomicstracker.api

import com.example.marvelcomicstracker.model.ComicDetalle
import com.example.marvelcomicstracker.model.ResultadoBusqueda
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

// La "lista de pedidos" que le podemos hacer a la API.
// Aquí NO hay código que se conecte: solo describimos cada dirección.
// Retrofit escribe el código de conexión por nosotros.
interface MarvelApi {

    // https://marvel.emreparker.com/v1/search/issues?q=spider-man
    //                               └──── @GET ─────┘ └ @Query("q") ┘
    @GET("v1/search/issues")
    suspend fun buscarComics(@Query("q") texto: String): ResultadoBusqueda

    // https://marvel.emreparker.com/v1/issues/6482
    //                               └ @GET ──┘└{id}┘
    @GET("v1/issues/{id}")
    suspend fun obtenerComic(@Path("id") id: Int): ComicDetalle
}
