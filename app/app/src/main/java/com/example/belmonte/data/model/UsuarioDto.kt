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
    idEmpresa = idEmpresa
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
