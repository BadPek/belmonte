package com.example.belmonte.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// Tabla "asignaciones_cupo": cupos que el admin de la empresa le da a cada trabajador.
@Entity(tableName = "asignaciones_cupo")
data class AsignacionCupo(
    @PrimaryKey(autoGenerate = true) val idAsignacion: Long = 0,
    val idCobroCupo: Long,
    val idUsuario: Long,
    val cantidadViajes: Int
)