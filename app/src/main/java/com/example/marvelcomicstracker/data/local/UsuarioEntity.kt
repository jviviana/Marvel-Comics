package com.example.marvelcomicstracker.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Una cuenta local (no hay servidor).
 *
 * La contrasena NUNCA se guarda en texto plano: se guarda el hash y el salt
 * con el que se calculo (ver PasswordHasher).
 */
@Entity(
    tableName = "usuarios",
    indices = [Index(value = ["nombreUsuario"], unique = true)],
)
data class UsuarioEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombreUsuario: String,
    val hashContrasena: String,
    val salt: String,
)
