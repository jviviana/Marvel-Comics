package com.example.marvelcomicstracker.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

/**
 * La base de datos local (SQLite) de la app.
 * Guarda las cuentas y los comics de cada coleccion.
 */
@Database(
    entities = [UsuarioEntity::class, ComicEntity::class],
    version = 1,
    exportSchema = false,
)
@TypeConverters(Convertidores::class)
abstract class MarvelDatabase : RoomDatabase() {

    abstract fun usuarioDao(): UsuarioDao

    abstract fun comicDao(): ComicDao

    companion object {
        @Volatile
        private var instancia: MarvelDatabase? = null

        fun obtener(context: Context): MarvelDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    MarvelDatabase::class.java,
                    "marvel.db",
                ).build().also { instancia = it }
            }
    }
}
