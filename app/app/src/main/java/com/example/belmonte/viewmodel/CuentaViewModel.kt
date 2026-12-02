package com.example.belmonte.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.belmonte.data.remote.ApiError
import com.example.belmonte.data.repository.UsuarioRepository
import com.example.belmonte.database.AppDatabase
import kotlinx.coroutines.launch

// Cambiar la contraseña del usuario logueado (PUT /api/v1/usuarios/{id}/contrasena)
class CuentaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = UsuarioRepository(AppDatabase.getDatabase(application).usuarioDao())

    var actual by mutableStateOf("")
    var nueva by mutableStateOf("")
    var repetir by mutableStateOf("")

    var mensajeError by mutableStateOf("")
        private set
    var enviando by mutableStateOf(false)
        private set
    var listo by mutableStateOf(false)
        private set

    fun guardar() {
        mensajeError = when {
            actual.isBlank() -> "Escribe tu contraseña actual"
            nueva.length < 8 -> "La nueva debe tener al menos 8 caracteres"
            nueva != repetir -> "Las contraseñas nuevas no coinciden"
            else -> ""
        }
        if (mensajeError.isNotEmpty()) return

        viewModelScope.launch {
            enviando = true
            try {
                val sesion = repository.obtenerSesion() ?: return@launch
                repository.cambiarContrasena(sesion.idUsuario, actual, nueva)
                listo = true
            } catch (e: Exception) {
                // Ej: 400 "La contraseña actual no es correcta"
                mensajeError = ApiError.mensaje(e)
            } finally {
                enviando = false
            }
        }
    }

    // Deja el formulario vacío para la próxima vez que se abra
    fun limpiar() {
        actual = ""; nueva = ""; repetir = ""
        mensajeError = ""; listo = false
    }
}
