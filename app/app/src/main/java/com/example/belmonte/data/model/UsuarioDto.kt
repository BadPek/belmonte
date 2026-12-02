package com.example.belmonte.data.model

import com.example.belmonte.model.Empresa
import com.example.belmonte.model.Usuario

// ---------------------------------------------------------------------------------
// Modelos de la API (DTO). Los nombres de los campos son IGUALES a los del JSON que
// devuelve el backend: si no calzan, Gson deja el campo en null.
// Todos son nullable (?) porque Gson no respeta los "no null" de Kotlin.
// ---------------------------------------------------------------------------------

// Lo que la app manda a POST /api/v1/usuarios/login
data class LoginRequest(
    val email: String,
    val contrasena: String
)

// Lo que devuelve POST /api/v1/usuarios/login (LoginResponseDTO.java):
// el token JWT + el usuario
data class LoginResponse(
    val token: String?,
    val tipo: String?,             // "Bearer"
    val expiraEnHoras: Long?,
    val usuario: UsuarioDto?
)

// Lo que devuelve ms-usuarios (UsuarioResponseDTO.java)
data class UsuarioDto(
    val idUsuario: Long?,
    val idRol: Int?,
    val rol: String?,          // ROLE_ADMIN, ROLE_SOLICITANTE, ...
    val idEmpresa: Long?,
    val rut: String?,
    val nombres: String?,
    val apellidos: String?,
    val email: String?,
    val telefono: String?,
    val activo: Boolean?
)

// DTO -> entidad de Room (la contraseña nunca viaja desde el backend)
fun UsuarioDto.aEntidad() = Usuario(
    idUsuario = idUsuario ?: 0,
    rut = rut ?: "",
    nombres = nombres ?: "",
    apellidos = apellidos ?: "",
    email = email ?: "",
    password = "",
    telefono = telefono ?: "",
    rol = rol ?: "",
    idEmpresa = idEmpresa,
    activo = activo ?: true
)

// Lo que devuelve GET /api/v1/empresas
data class EmpresaDto(
    val idEmpresa: Long?,
    val rutEmpresa: String?,
    val razonSocial: String?,
    val telefono: String?,
    val emailContacto: String?
)

fun EmpresaDto.aEntidad() = Empresa(
    idEmpresa = idEmpresa ?: 0,
    rutEmpresa = rutEmpresa ?: "",
    razonSocial = razonSocial ?: "",
    telefono = telefono ?: "",
    emailContacto = emailContacto ?: ""
)

// POST /api/v1/usuarios  (el admin crea un usuario; el backend guarda la clave con BCrypt)
data class UsuarioRequest(
    val idRol: Int,                 // 1 admin, 2 admin empresa, 3 solicitante, 4 conductor
    val idEmpresa: Long?,           // solo roles 2 y 3
    val rut: String,
    val nombres: String,
    val apellidos: String,
    val email: String,
    val contrasena: String,
    val telefono: String,
    val claseLicencia: String?      // solo conductores
)

// PUT /api/v1/usuarios/{id}/contrasena
data class CambioContrasenaRequest(
    val actual: String,
    val nueva: String
)
