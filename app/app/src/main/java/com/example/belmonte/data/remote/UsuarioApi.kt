package com.example.belmonte.data.remote

import com.example.belmonte.data.model.EmpresaDto
import com.example.belmonte.data.model.LoginRequest
import com.example.belmonte.data.model.UsuarioDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

// ms-usuarios (puerto 8081) -> UsuarioController.java y EmpresaController.java
interface UsuarioApi {

    // CU-01: POST /api/v1/usuarios/login  (401 si la clave es incorrecta)
    @POST("api/v1/usuarios/login")
    suspend fun login(@Body request: LoginRequest): UsuarioDto

    // GET /api/v1/usuarios?idRol=4  -> conductores   ·   ?idEmpresa=1 -> trabajadores
    @GET("api/v1/usuarios")
    suspend fun listar(
        @Query("idRol") idRol: Int? = null,
        @Query("idEmpresa") idEmpresa: Long? = null
    ): List<UsuarioDto>

    @GET("api/v1/usuarios/{id}")
    suspend fun obtener(@Path("id") id: Long): UsuarioDto

    @GET("api/v1/empresas")
    suspend fun listarEmpresas(): List<EmpresaDto>
}
