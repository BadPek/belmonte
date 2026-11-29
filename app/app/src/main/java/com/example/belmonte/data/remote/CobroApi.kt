package com.example.belmonte.data.remote

import com.example.belmonte.data.model.AsignacionDto
import com.example.belmonte.data.model.AsignacionRequest
import com.example.belmonte.data.model.CobroCupoDto
import com.example.belmonte.data.model.CobroDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

// ms-cobros (puerto 8084) -> CobroController.java y CupoController.java
interface CobroApi {

    @GET("api/v1/cobros")
    suspend fun listarCobros(@Query("idEmpresa") idEmpresa: Long): List<CobroDto>

    // Todas las líneas de paquetes (30 auto, 20 van...)
    @GET("api/v1/cupos")
    suspend fun listarLineas(): List<CobroCupoDto>

    // Reparto de cupos (?idUsuario=3 para un trabajador, sin filtro para todos)
    @GET("api/v1/cupos/asignaciones")
    suspend fun listarAsignaciones(@Query("idUsuario") idUsuario: Long? = null): List<AsignacionDto>

    @POST("api/v1/cupos/asignaciones")
    suspend fun asignarCupos(@Body request: AsignacionRequest): AsignacionDto
}
