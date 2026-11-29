package com.example.belmonte.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// Tabla "incidencias": problemas que reporta el conductor en un viaje.
@Entity(tableName = "incidencias")
data class Incidencia(
    @PrimaryKey(autoGenerate = true) val idIncidencia: Long = 0,
    val idViaje: Long,
    val idConductor: Long,
    val tipoIncidencia: String,
    val descripcion: String,
    val fechaRegistro: String
)