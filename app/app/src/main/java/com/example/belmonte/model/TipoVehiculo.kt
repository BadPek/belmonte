package com.example.belmonte.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// Tabla "tipos_vehiculo": Auto, Van y Camión.
@Entity(tableName = "tipos_vehiculo")
data class TipoVehiculo(
    @PrimaryKey val idTipoVehiculo: Int,
    val codigo: String,       // AUTO, VAN, CAMION
    val nombre: String,
    val descripcion: String,
    val kmIncluidos: Int,     // km que cubre 1 cupo
    val valorKmExtra: Int     // valor de cada km sobre el tope
)