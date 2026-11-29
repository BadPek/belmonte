package com.example.belmonte.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.belmonte.database.AppDatabase
import com.example.belmonte.database.DatosPrueba
import com.example.belmonte.repository.UsuarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LoginViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: UsuarioRepository

    init {
        val db = AppDatabase.getDatabase(application)
        repository = UsuarioRepository(db.usuarioDao())
        // La primera vez que se abre la app, carga los datos de prueba
        viewModelScope.launch {
            DatosPrueba.cargar(db)
        }
    }

    // Lo que el usuario escribe en pantalla
    var mail by mutableStateOf("")
        private set
    var password by mutableStateOf("")
        private set
    var textoVisible by mutableStateOf(false)
        private set
    var mensajeError by mutableStateOf("")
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
            try {
                val usuario = repository.login(mail.trim(), password)
                if (usuario != null) {
                    repository.guardarSesion(usuario.idUsuario)
                    mensajeError = ""
                    _rolLogueado.value = usuario.rol
                    println("FSR: login correcto -> ${usuario.email} (${usuario.rol})")
                } else {
                    mensajeError = "Correo o contraseña incorrectos"
                }
            } catch (e: Exception) {
                mensajeError = "Error al iniciar sesión"
                println("FSR: error en login -> ${e.message}")
            }
        }
    }

    // Se llama después de navegar, para no volver a navegar dos veces
    fun limpiarRol() { _rolLogueado.value = "" }
}