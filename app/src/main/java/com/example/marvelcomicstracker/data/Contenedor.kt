package com.example.marvelcomicstracker.data

import android.content.Context
import com.example.marvelcomicstracker.data.local.MarvelDatabase
import com.example.marvelcomicstracker.data.prefs.PreferenciasApp
import com.example.marvelcomicstracker.api.MarvelApi
import com.example.marvelcomicstracker.api.RetrofitCliente

/**
 * Crea una sola vez la base de datos, las preferencias, la API y los repositorios,
 * y los comparte con todos los ViewModels.
 *
 * Es una forma sencilla de "inyectar" dependencias sin librerias extra.
 */
class Contenedor private constructor(context: Context) {

    private val baseDatos = MarvelDatabase.obtener(context)

    val preferencias = PreferenciasApp(context)

    val usuarioRepositorio = UsuarioRepositorio(baseDatos.usuarioDao(), preferencias)

    val comicRepositorio = ComicRepositorio(baseDatos.comicDao())

    val api: MarvelApi = RetrofitCliente.api

    companion object {
        @Volatile
        private var instancia: Contenedor? = null

        fun obtener(context: Context): Contenedor =
            instancia ?: synchronized(this) {
                instancia ?: Contenedor(context.applicationContext).also { instancia = it }
            }
    }
}
