package com.example.belmonte.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// Tabla "viajes": entidad central de la app.
@Entity(tableName = "viajes")
data class Viaje(
    @PrimaryKey(autoGenerate = true) val idViaje: Long = 0,
    val idSolicitante: Long,
    val idEmpresa: Long,
    val idTipoVehiculo: Int,
    val idConductor: Long? = null,      // null mientras está PENDIENTE
    val idVehiculo: Long? = null,
    val estado: String = EstadoViaje.PENDIENTE,
    val nombrePasajero: String,
    val telefonoPasajero: String?,
    val cantidadPasajeros: Int,
    val descripcionCarga: String?,      // solo camión
    val fechaServicio: String,          // "2026-10-28"
    val horaServicio: String,           // "09:00"
    val direccionOrigen: String,
    val latitudOrigen: Double,
    val longitudOrigen: Double,
    val direccionDestino: String,
    val latitudDestino: Double,
    val longitudDestino: Double,
    val numeroVuelo: String?,
    val observaciones: String?,
    val distanciaKm: Double,
    val kmExtra: Double,
    val cargoExtra: Int
)