package com.example.belmonte.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.belmonte.database.AppDatabase
import com.example.belmonte.model.EstadoViaje
import com.example.belmonte.model.Viaje
import com.example.belmonte.repository.UsuarioRepository
import com.example.belmonte.repository.ViajeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AdminViewModel(application: Application) : AndroidViewModel(application) {

    private val usuarioRepository: UsuarioRepository
    private val viajeRepository: ViajeRepository

    private val _pendientes = MutableStateFlow<List<Viaje>>(emptyList())
    val pendientes: StateFlow<List<Viaje>> = _pendientes.asStateFlow()

    private val _asignados = MutableStateFlow<List<Viaje>>(emptyList())
    val asignados: StateFlow<List<Viaje>> = _asignados.asStateFlow()

    private val _enCurso = MutableStateFlow<List<Viaje>>(emptyList())
    val enCurso: StateFlow<List<Viaje>> = _enCurso.asStateFlow()

    init {
        val db = AppDatabase.getDatabase(application)
        usuarioRepository = UsuarioRepository(db.usuarioDao())
        viajeRepository = ViajeRepository(db.viajeDao())

        // Tres listas "vivas": se actualizan solas cuando cambia un viaje
        viewModelScope.launch {
            viajeRepository.listarPorEstado(EstadoViaje.PENDIENTE).collect { _pendientes.value = it }
        }
        viewModelScope.launch {
            viajeRepository.listarPorEstado(EstadoViaje.ASIGNADO).collect { _asignados.value = it }
        }
        viewModelScope.launch {
            viajeRepository.listarPorEstado(EstadoViaje.EN_CURSO).collect { _enCurso.value = it }
        }
    }

    fun cerrarSesion(alTerminar: () -> Unit) {
        viewModelScope.launch {
            usuarioRepository.cerrarSesion()
            alTerminar()
        }
    }
}