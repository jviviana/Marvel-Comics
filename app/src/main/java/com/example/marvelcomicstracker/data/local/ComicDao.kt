package com.example.marvelcomicstracker.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ComicDao {

    // La coleccion se observa como Flow: si cambia en Room, la pantalla se actualiza sola.
    @Query("SELECT * FROM comics_coleccion WHERE usuarioId = :usuarioId ORDER BY titulo ASC")
    fun observarColeccion(usuarioId: Long): Flow<List<ComicEntity>>

    @Query(
        "SELECT * FROM comics_coleccion " +
            "WHERE usuarioId = :usuarioId AND comicId = :comicId LIMIT 1",
    )
    suspend fun buscar(usuarioId: Long, comicId: Int): ComicEntity?

    @Query(
        "SELECT EXISTS(SELECT 1 FROM comics_coleccion " +
            "WHERE usuarioId = :usuarioId AND comicId = :comicId)",
    )
    suspend fun existe(usuarioId: Long, comicId: Int): Boolean

    // IGNORE: si ya existe (mismo usuarioId + comicId) no inserta ni lanza error.
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertar(comic: ComicEntity): Long

    @Update
    suspend fun actualizar(comic: ComicEntity)

    @Query("DELETE FROM comics_coleccion WHERE usuarioId = :usuarioId AND comicId = :comicId")
    suspend fun eliminar(usuarioId: Long, comicId: Int)

    @Query(
        "SELECT COUNT(*) FROM comics_coleccion " +
            "WHERE usuarioId = :usuarioId AND estado = 'PENDIENTE'",
    )
    suspend fun contarPendientes(usuarioId: Long): Int
}
