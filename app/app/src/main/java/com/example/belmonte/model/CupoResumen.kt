package com.example.belmonte.model

// NO es tabla (no tiene @Entity): es el resultado de una consulta de cupos.
data class CupoResumen(
    val idCobroCupo: Long,
    val idTipoVehiculo: Int,
    val contratados: Int,
    val repartidos: Int
)