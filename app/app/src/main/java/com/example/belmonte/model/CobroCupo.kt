package com.example.belmonte.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// Tabla "cobro_cupos": detalle del paquete (ej: 30 viajes en auto).
@Entity(tableName = "cobro_cupos")
data class CobroCupo(
    @PrimaryKey(autoGenerate = true) val idCobroCupo: Long = 0,
    val idCobro: Long,
    val idTipoVehiculo: Int,
    val cantidadViajes: Int
)