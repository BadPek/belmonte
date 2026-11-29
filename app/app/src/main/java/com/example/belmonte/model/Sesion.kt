package com.example.belmonte.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// Tabla "sesion": guarda quién inició sesión (máximo 1 fila).
@Entity(tableName = "sesion")
data class Sesion(
    @PrimaryKey val id: Int = 1,
    val idUsuario: Long
)