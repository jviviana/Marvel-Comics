package com.example.marvelcomicstracker.api

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

// Arma Retrofit UNA sola vez y lo comparte con toda la app.
// "object" en Kotlin = existe una única copia (no se hace new / no se repite).
object RetrofitCliente {

    // La parte de la dirección que se repite en todos los pedidos.
    // Debe terminar en "/".
    private const val URL_BASE = "https://marvel.emreparker.com/"

    // Escribe en el Logcat cada pedido: dirección, código (200 = OK) y tiempo.
    private val logs = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }

    // OkHttp es el que realmente viaja por internet.
    // La API a veces es lenta, por eso le damos 30 segundos.
    private val clienteHttp = OkHttpClient.Builder()
        .addInterceptor(logs)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    // Retrofit une todo:
    //   URL_BASE + la dirección de @GET  → a dónde ir
    //   clienteHttp                      → cómo viajar
    //   Gson                             → convierte el JSON en nuestras clases del Paso 1
    val api: MarvelApi = Retrofit.Builder()
        .baseUrl(URL_BASE)
        .client(clienteHttp)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(MarvelApi::class.java)
}
