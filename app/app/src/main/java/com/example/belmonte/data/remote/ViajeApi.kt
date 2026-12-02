package com.example.belmonte.data.remote

import com.example.belmonte.data.model.AsignarRequest
import com.example.belmonte.data.model.CambioEstadoRequest
import com.example.belmonte.data.model.HistorialDto
import com.example.belmonte.data.model.IncidenciaDto
import com.example.belmonte.data.model.IncidenciaRequest
import com.example.belmonte.data.model.LiberarRequest
import com.example.belmonte.data.model.ReasignarRequest
import com.example.belmonte.data.model.ViajeDto
import com.example.belmonte.data.model.ViajeRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// ms-viajes (puerto 8082) -> ViajeController.java
interface ViajeApi {

    // CU-02: el solicitante pide un viaje (queda PENDIENTE)
    @POST("api/v1/viajes")
    suspend fun crear(@Body request: ViajeRequest): ViajeDto

    // CU-04 ?idConductor=6 · Mis viajes ?idSolicitante=3 · Empresa ?idEmpresa=1 · Admin: sin filtro
    @GET("api/v1/viajes")
    suspend fun listar(
        @Query("idSolicitante") idSolicitante: Long? = null,
        @Query("idConductor") idConductor: Long? = null,
        @Query("idEmpresa") idEmpresa: Long? = null
    ): List<ViajeDto>

    // CU-09: seguimiento
    @GET("api/v1/viajes/{id}")
    suspend fun obtener(@Path("id") id: Long): ViajeDto

    // CU-03
    @PUT("api/v1/viajes/{id}/asignar")
    suspend fun asignar(@Path("id") id: Long, @Body request: AsignarRequest): ViajeDto

    // CU-10
    // CU-10 A1: devolver a PENDIENTE (queda sin conductor)
    @PUT("api/v1/viajes/{id}/liberar")
    suspend fun liberar(@Path("id") id: Long, @Body request: LiberarRequest): ViajeDto

    @PUT("api/v1/viajes/{id}/reasignar")
    suspend fun reasignar(@Path("id") id: Long, @Body request: ReasignarRequest): ViajeDto

    // CU-05 iniciar (3), CU-07 finalizar (4), cancelar (5)
    @PUT("api/v1/viajes/{id}/estado")
    suspend fun cambiarEstado(@Path("id") id: Long, @Body request: CambioEstadoRequest): ViajeDto

    @GET("api/v1/viajes/{id}/historial")
    suspend fun historial(@Path("id") id: Long): List<HistorialDto>

    // CU-08
    @GET("api/v1/viajes/{id}/incidencias")
    suspend fun incidencias(@Path("id") id: Long): List<IncidenciaDto>

    @POST("api/v1/viajes/{id}/incidencias")
    suspend fun reportarIncidencia(@Path("id") id: Long, @Body request: IncidenciaRequest): IncidenciaDto
}
