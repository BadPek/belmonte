package com.example.belmonte.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.belmonte.data.model.UsuarioRequest
import com.example.belmonte.data.remote.ApiError
import com.example.belmonte.data.repository.UsuarioRepository
import com.example.belmonte.database.AppDatabase
import com.example.belmonte.model.Empresa
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// El admin de Belmonte crea usuarios nuevos (POST /api/v1/usuarios)
class NuevoUsuarioViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = UsuarioRepository(AppDatabase.getDatabase(application).usuarioDao())

    // Empresas cliente (vienen del backend y quedan en Room al sincronizar)
    val empresas: StateFlow<List<Empresa>> = repository.listarEmpresas()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Campos del formulario
    var idRol by mutableStateOf(3)          // 1 admin, 2 admin empresa, 3 solicitante, 4 conductor
    var idEmpresa by mutableStateOf<Long?>(null)
    var nombres by mutableStateOf("")
    var apellidos by mutableStateOf("")
    var rut by mutableStateOf("")
    var email by mutableStateOf("")
    var telefono by mutableStateOf("+569")
    var contrasena by mutableStateOf("")
    var claseLicencia by mutableStateOf("A2")

    var mensajeError by mutableStateOf("")
        private set
    var enviando by mutableStateOf(false)
        private set
    // Texto del usuario recién creado ("" mientras no se crea)
    var creado by mutableStateOf("")
        private set

    // Roles 2 y 3 pertenecen a una empresa; 1 y 4 son personal de Belmonte
    fun necesitaEmpresa(): Boolean = idRol == 2 || idRol == 3

    fun cambiarRol(nuevo: Int) {
        idRol = nuevo
        if (!necesitaEmpresa()) idEmpresa = null
    }

    fun crear() {
        // Validaciones en la app (el backend las vuelve a revisar)
        mensajeError = when {
            nombres.isBlank() || apellidos.isBlank() -> "Escribe nombres y apellidos"
            !rut.trim().matches(Regex("^\\d{7,8}-[\\dkK]$")) -> "RUT inválido (formato 12345678-9)"
            !email.contains("@") || !email.contains(".") -> "Correo inválido"
            telefono.length < 9 -> "Teléfono inválido"
            contrasena.length < 8 -> "La contraseña debe tener al menos 8 caracteres"
            necesitaEmpresa() && idEmpresa == null -> "Elige la empresa"
            idRol == 4 && claseLicencia.isBlank() -> "Escribe la clase de licencia"
            else -> ""
        }
        if (mensajeError.isNotEmpty()) return

        viewModelScope.launch {
            enviando = true
            try {
                val usuario = repository.crear(
                    UsuarioRequest(
                        idRol = idRol,
                        idEmpresa = if (necesitaEmpresa()) idEmpresa else null,
                        rut = rut.trim().uppercase(),
                        nombres = nombres.trim(),
                        apellidos = apellidos.trim(),
                        email = email.trim().lowercase(),
                        contrasena = contrasena,
                        telefono = telefono.trim(),
                        claseLicencia = if (idRol == 4) claseLicencia.trim() else null
                    )
                )
                creado = "${usuario.nombres} ${usuario.apellidos} (${usuario.email})"
            } catch (e: Exception) {
                // Ej: 400 "El email ... ya está registrado"
                mensajeError = ApiError.mensaje(e)
            } finally {
                enviando = false
            }
        }
    }
}
