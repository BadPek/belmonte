package com.example.belmonte.data.remote

import com.example.belmonte.data.model.TipoVehiculoDto
import com.example.belmonte.data.model.VehiculoDto
import retrofit2.http.GET

// ms-vehiculos (puerto 8083) -> VehiculoController.java y TipoVehiculoController.java
interface VehiculoApi {

    @GET("api/v1/tipos-vehiculo")
    suspend fun listarTipos(): List<TipoVehiculoDto>

    @GET("api/v1/vehiculos")
    suspend fun listarVehiculos(): List<VehiculoDto>
}
