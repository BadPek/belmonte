package com.example.belmonte.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.belmonte.data.remote.ApiError
import com.example.belmonte.database.AppDatabase
import com.example.belmonte.model.Usuario
import com.example.belmonte.model.Viaje
import com.example.belmonte.data.repository.SincronizarRepository
import com.example.belmonte.data.repository.UsuarioRepository
import com.example.belmonte.data.repository.ViajeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ConductorViewModel(application: Application) : AndroidViewModel(application) {

    private val usuarioRepository: UsuarioRepository
    private val viajeRepository: ViajeRepository
    private val sincronizador: SincronizarRepository

    // CU-04 A1: si no hay señal, se muestran los viajes guardados en Room con este aviso
    var aviso by mutableStateOf("")
        private set

    private val _usuario = MutableStateFlow<Usuario?>(null)
    val usuario: StateFlow<Usuario?> = _usuario.asStateFlow()

    private val _viajes = MutableStateFlow<List<Viaje>>(emptyList())
    val viajes: StateFlow<List<Viaje>> = _viajes.asStateFlow()

    init {
        val db = AppDatabase.getDatabase(application)
        usuarioRepository = UsuarioRepository(db.usuarioDao())
        viajeRepository = ViajeRepository(db.viajeDao())
        sincronizador = SincronizarRepository(db)

        viewModelScope.launch {
            try {
                val sesion = usuarioRepository.obtenerSesion() ?: return@launch
                _usuario.value = usuarioRepository.obtenerUsuario(sesion.idUsuario)
                // Viajes donde idConductor = el usuario logueado
                viajeRepository.listarPorConductor(sesion.idUsuario).collect { _viajes.value = it }
            } catch (e: Exception) {
                println("FSR: error cargando conductor -> ${e.message}")
            }
        }
        refrescar()
    }

    // Pide los datos al backend y los deja en Room (las listas de arriba se actualizan solas)
    fun refrescar() {
        viewModelScope.launch {
            try {
                sincronizador.sincronizarTodo()
                aviso = ""
            } catch (e: Exception) {
                aviso = if (ApiError.esSinConexion(e)) "Modo sin conexión: mostrando los últimos datos guardados"
                        else ApiError.mensaje(e)
                println("FSR: error sincronizando -> ${e.message}")
            }
        }
    }

    fun cerrarSesion(alTerminar: () -> Unit) {
        viewModelScope.launch {
            usuarioRepository.cerrarSesion()
            alTerminar()
        }
    }
}