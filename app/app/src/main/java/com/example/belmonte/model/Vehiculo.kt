package com.example.belmonte.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// Tabla "vehiculos": flota de Belmonte. La patente va en el código QR.
@Entity(tableName = "vehiculos")
data class Vehiculo(
    @PrimaryKey(autoGenerate = true) val idVehiculo: Long = 0,
    val idTipoVehiculo: Int,
    val patente: String,
    val marca: String,
    val modelo: String,
    val anio: Int,
    val color: String,
    val capacidadPasajeros: Int
)