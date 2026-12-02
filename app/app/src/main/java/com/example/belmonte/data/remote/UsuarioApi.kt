package com.example.belmonte.data.remote

import com.example.belmonte.data.model.CambioContrasenaRequest
import com.example.belmonte.data.model.EmpresaDto
import com.example.belmonte.data.model.LoginRequest
import com.example.belmonte.data.model.LoginResponse
import com.example.belmonte.data.model.UsuarioDto
import com.example.belmonte.data.model.UsuarioRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// ms-usuarios (puerto 8081) -> UsuarioController.java y EmpresaController.java
interface UsuarioApi {

    // CU-01: POST /api/v1/usuarios/login  -> token JWT + usuario (401 si la clave es incorrecta)
    @POST("api/v1/usuarios/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    // GET /api/v1/usuarios?idRol=4  -> conductores   ·   ?idEmpresa=1 -> trabajadores
    @GET("api/v1/usuarios")
    suspend fun listar(
        @Query("idRol") idRol: Int? = null,
        @Query("idEmpresa") idEmpresa: Long? = null
    ): List<UsuarioDto>

    @GET("api/v1/usuarios/{id}")
    suspend fun obtener(@Path("id") id: Long): UsuarioDto

    // El admin de Belmonte crea un usuario nuevo
    @POST("api/v1/usuarios")
    suspend fun crear(@Body request: UsuarioRequest): UsuarioDto

    // Cada usuario cambia su propia contraseña (el backend revisa la actual)
    @PUT("api/v1/usuarios/{id}/contrasena")
    suspend fun cambiarContrasena(@Path("id") id: Long, @Body request: CambioContrasenaRequest): UsuarioDto

    // Activar / desactivar (borrado lógico): PUT /api/v1/usuarios/{id}/activo?activo=false
    @PUT("api/v1/usuarios/{id}/activo")
    suspend fun cambiarActivo(@Path("id") id: Long, @Query("activo") activo: Boolean): UsuarioDto

    @GET("api/v1/empresas")
    suspend fun listarEmpresas(): List<EmpresaDto>
}
