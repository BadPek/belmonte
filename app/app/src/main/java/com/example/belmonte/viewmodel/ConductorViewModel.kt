package com.example.belmonte.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.belmonte.database.AppDatabase
import com.example.belmonte.model.Usuario
import com.example.belmonte.model.Viaje
import com.example.belmonte.repository.UsuarioRepository
import com.example.belmonte.repository.ViajeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ConductorViewModel(application: Application) : AndroidViewModel(application) {

    private val usuarioRepository: UsuarioRepository
    private val viajeRepository: ViajeRepository

    private val _usuario = MutableStateFlow<Usuario?>(null)
    val usuario: StateFlow<Usuario?> = _usuario.asStateFlow()

    private val _viajes = MutableStateFlow<List<Viaje>>(emptyList())
    val viajes: StateFlow<List<Viaje>> = _viajes.asStateFlow()

    init {
        val db = AppDatabase.getDatabase(application)
        usuarioRepository = UsuarioRepository(db.usuarioDao())
        viajeRepository = ViajeRepository(db.viajeDao())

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
    }

    fun cerrarSesion(alTerminar: () -> Unit) {
        viewModelScope.launch {
            usuarioRepository.cerrarSesion()
            alTerminar()
        }
    }
}