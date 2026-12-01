package com.example.belmonte.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.belmonte.data.remote.ApiError
import com.example.belmonte.database.AppDatabase
import com.example.belmonte.data.repository.UsuarioRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.HttpException

class LoginViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = UsuarioRepository(db.usuarioDao())

    // Lo que el usuario escribe en pantalla
    var mail by mutableStateOf("")
        private set
    var password by mutableStateOf("")
        private set
    var textoVisible by mutableStateOf(false)
        private set
    var mensajeError by mutableStateOf("")
        private set
    var cargando by mutableStateOf(false)
        private set

    // Rol del usuario que inició sesión ("" = nadie todavía)
    private val _rolLogueado = MutableStateFlow("")
    val rolLogueado: StateFlow<String> = _rolLogueado.asStateFlow()

    fun cambiarMail(nuevo: String) { mail = nuevo }
    fun cambiarPassword(nuevo: String) { password = nuevo }
    fun cambiarVisibilidad() { textoVisible = !textoVisible }

    fun login() {
        if (mail.isBlank() || password.isBlank()) {
            mensajeError = "Completa correo y contraseña"
            return
        }
        viewModelScope.launch {
            cargando = true
            try {
                // CU-01: POST /api/v1/usuarios/login (el backend compara con BCrypt)
                val usuario = repository.login(mail.trim(), password)

                // Borra la copia local del usuario anterior y guarda la sesión nueva en Room
                withContext(Dispatchers.IO) { db.clearAllTables() }
                repository.guardarSesion(usuario)

                mensajeError = ""
                _rolLogueado.value = usuario.rol
                println("FSR: login correcto -> ${usuario.email} (${usuario.rol})")
            } catch (e: HttpException) {
                // A1: el backend respondió 401
                mensajeError = if (e.code() == 401) "Usuario o clave incorrectos" else ApiError.mensaje(e)
            } catch (e: Exception) {
                // A2: backend apagado o sin red -> "Sin conexión al servidor central"
                mensajeError = ApiError.mensaje(e)
                println("FSR: error en login -> ${e.javaClass.simpleName}: ${e.message}")
            } finally {
                cargando = false
            }
        }
    }

    // Se llama después de navegar, para no volver a navegar dos veces
    fun limpiarRol() { _rolLogueado.value = "" }
}