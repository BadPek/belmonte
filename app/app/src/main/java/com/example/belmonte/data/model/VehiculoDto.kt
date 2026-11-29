package com.example.belmonte.data.model

import com.example.belmonte.model.TipoVehiculo
import com.example.belmonte.model.Vehiculo

// Lo que devuelve GET /api/v1/tipos-vehiculo
data class TipoVehiculoDto(
    val idTipoVehiculo: Int?,
    val codigo: String?,
    val nombre: String?,
    val descripcion: String?,
    val kmIncluidos: Int?,
    val valorKmExtra: Int?
)

fun TipoVehiculoDto.aEntidad() = TipoVehiculo(
    idTipoVehiculo = idTipoVehiculo ?: 0,
    codigo = codigo ?: "",
    nombre = nombre ?: "",
    descripcion = descripcion ?: "",
    kmIncluidos = kmIncluidos ?: 0,
    valorKmExtra = valorKmExtra ?: 0
)

// Lo que devuelve GET /api/v1/vehiculos
data class VehiculoDto(
    val idVehiculo: Long?,
    val idTipoVehiculo: Int?,
    val patente: String?,
    val marca: String?,
    val modelo: String?,
    val anio: Int?,
    val color: String?,
    val capacidadPasajeros: Int?
)

fun VehiculoDto.aEntidad() = Vehiculo(
    idVehiculo = idVehiculo ?: 0,
    idTipoVehiculo = idTipoVehiculo ?: 0,
    patente = patente ?: "",
    marca = marca ?: "",
    modelo = modelo ?: "",
    anio = anio ?: 0,
    color = color ?: "",
    capacidadPasajeros = capacidadPasajeros ?: 0
)
