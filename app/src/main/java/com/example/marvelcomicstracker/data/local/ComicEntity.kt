package com.example.marvelcomicstracker.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Un comic guardado en la coleccion de un usuario.
 *
 * Guardamos una copia de los datos que nos interesan (titulo, portada, etc.)
 * para que la coleccion siga visible al cerrar y abrir la app, incluso sin internet.
 *
 * La restriccion unica (usuarioId, comicId) evita comics duplicados
 * en la misma coleccion.
 */
@Entity(
    tableName = "comics_coleccion",
    foreignKeys = [
        ForeignKey(
            entity = UsuarioEntity::class,
            parentColumns = ["id"],
            childColumns = ["usuarioId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["usuarioId", "comicId"], unique = true),
        Index(value = ["usuarioId"]),
    ],
)
data class ComicEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val usuarioId: Long,
    val comicId: Int,
    val titulo: String,
    val seriesName: String?,
    val issueNumber: String?,
    val onSaleDate: String?,
    val coverPath: String?,
    val coverExtension: String?,
    val estado: EstadoLectura = EstadoLectura.PENDIENTE,
)
