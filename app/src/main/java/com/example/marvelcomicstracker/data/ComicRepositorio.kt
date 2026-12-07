package com.example.marvelcomicstracker.data

import com.example.marvelcomicstracker.data.local.ComicDao
import com.example.marvelcomicstracker.data.local.ComicEntity
import com.example.marvelcomicstracker.data.local.EstadoLectura
import com.example.marvelcomicstracker.model.ComicDetalle
import kotlinx.coroutines.flow.Flow

/**
 * Reglas de la coleccion:
 * - no se permiten comics duplicados,
 * - solo se puede cambiar el estado si el comic ya esta en la coleccion.
 */
class ComicRepositorio(private val comicDao: ComicDao) {

    fun observarColeccion(usuarioId: Long): Flow<List<ComicEntity>> =
        comicDao.observarColeccion(usuarioId)

    suspend fun buscar(usuarioId: Long, comicId: Int): ComicEntity? =
        comicDao.buscar(usuarioId, comicId)

    /**
     * Devuelve true si se agrego. Devuelve false si ya estaba (duplicado).
     */
    suspend fun agregar(usuarioId: Long, detalle: ComicDetalle): Boolean {
        if (comicDao.existe(usuarioId, detalle.id)) return false

        val insertados = comicDao.insertar(
            ComicEntity(
                usuarioId = usuarioId,
                comicId = detalle.id,
                titulo = detalle.title ?: "Comic sin titulo",
                seriesName = detalle.seriesName,
                issueNumber = detalle.issueNumber,
                onSaleDate = detalle.onSaleDate,
                coverPath = detalle.cover?.path,
                coverExtension = detalle.cover?.extension,
                estado = EstadoLectura.PENDIENTE,
            ),
        )
        return insertados != -1L
    }

    suspend fun quitar(usuarioId: Long, comicId: Int) {
        comicDao.eliminar(usuarioId, comicId)
    }

    /**
     * Solo cambia el estado si el comic ya pertenece a la coleccion.
     * Devuelve true si se pudo cambiar.
     */
    suspend fun cambiarEstado(
        usuarioId: Long,
        comicId: Int,
        nuevoEstado: EstadoLectura,
    ): Boolean {
        val actual = comicDao.buscar(usuarioId, comicId) ?: return false
        comicDao.actualizar(actual.copy(estado = nuevoEstado))
        return true
    }

    suspend fun contarPendientes(usuarioId: Long): Int =
        comicDao.contarPendientes(usuarioId)
}
