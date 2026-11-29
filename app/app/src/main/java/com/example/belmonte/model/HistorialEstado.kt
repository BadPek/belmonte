package com.example.belmonte.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// Tabla "historial_estados": cada cambio de estado de un viaje (quién y cuándo).
@Entity(tableName = "historial_estados")
data class HistorialEstado(
    @PrimaryKey(autoGenerate = true) val idHistorial: Long = 0,
    val idViaje: Long,
    val estado: String,
    val idUsuario: Long,
    val fechaCambio: String,
    val observacion: String?
)