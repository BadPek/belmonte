package com.example.belmonte.data.model

// Cuerpo de error del backend (GlobalExceptionHandler.java):
// { "timestamp": "...", "status": 400, "error": "mensaje", "campos": { "fecha": "..." } }
data class ErrorDto(
    val status: Int?,
    val error: String?,
    val campos: Map<String, String>?
)
