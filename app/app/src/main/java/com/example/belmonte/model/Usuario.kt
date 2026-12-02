package com.example.belmonte.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// Tabla "usuarios": todas las personas que inician sesión en la app.
@Entity(tableName = "usuarios")
data class Usuario(
    @PrimaryKey(autoGenerate = true) val idUsuario: Long = 0,
    val rut: String,
    val nombres: String,
    val apellidos: String,
    val email: String,
    val password: String,
    val telefono: String,
    val rol: String,        // uno de los valores de Rol
    val idEmpresa: Long?,   // null para el personal de Belmonte
    val activo: Boolean = true  // false = desactivado por el admin (no puede iniciar sesión)
)