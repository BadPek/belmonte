package com.example.belmonte.data.remote

import com.example.belmonte.data.model.ErrorDto
import com.google.gson.Gson
import retrofit2.HttpException
import java.io.IOException

// Convierte cualquier error de Retrofit en un mensaje para mostrar en pantalla
object ApiError {

    fun mensaje(e: Exception): String = when (e) {
        // El backend respondió, pero con error (400, 401, 404, 409, 503...)
        is HttpException -> leerCuerpo(e) ?: when (e.code()) {
            // 401 sin mensaje = el API Gateway rechazó el token JWT (vencido o no enviado)
            401 -> "Tu sesión expiró: cierra sesión y vuelve a entrar"
            // 403 = token válido, pero el rol no tiene permiso (Spring Security en el gateway)
            403 -> "Tu usuario no tiene permiso para esta acción"
            else -> "Error del servidor (${e.code()})"
        }
        // No hubo respuesta: backend apagado, sin internet, IP mala
        is IOException -> "Sin conexión al servidor central"
        else -> "Error inesperado: ${e.message}"
    }

    // ¿El error es por falta de conexión? (para el "Modo sin conexión")
    fun esSinConexion(e: Exception): Boolean = e is IOException

    // Lee el JSON de GlobalExceptionHandler: { "error": "...", "campos": {...} }
    private fun leerCuerpo(e: HttpException): String? = try {
        val json = e.response()?.errorBody()?.string()
        val error = Gson().fromJson(json, ErrorDto::class.java)
        val detalle = error?.campos?.values?.firstOrNull()
        if (detalle != null) "${error.error}: $detalle" else error?.error
    } catch (ex: Exception) {
        null
    }
}
