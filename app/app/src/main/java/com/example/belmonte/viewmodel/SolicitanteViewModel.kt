package com.example.belmonte.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.belmonte.database.AppDatabase
import com.example.belmonte.model.Usuario
import com.example.belmonte.model.Viaje
import com.example.belmonte.repository.CobroRepository
import com.example.belmonte.repository.UsuarioRepository
import com.example.belmonte.repository.ViajeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.YearMonth

class SolicitanteViewModel(application: Application) : AndroidViewModel(application) {

    private val usuarioRepository: UsuarioRepository
    private val viajeRepository: ViajeRepository
    private val cobroRepository: CobroRepository

    // Mes actual en formato "2026-10"
    private val periodo = YearMonth.now().toString()

    private val _usuario = MutableStateFlow<Usuario?>(null)
    val usuario: StateFlow<Usuario?> = _usuario.asStateFlow()

    private val _viajes = MutableStateFlow<List<Viaje>>(emptyList())
    val viajes: StateFlow<List<Viaje>> = _viajes.asStateFlow()

    // Cupos disponibles: posición 0 = Auto, 1 = Van, 2 = Camión
    private val _cupos = MutableStateFlow(listOf(0, 0, 0))
    val cupos: StateFlow<List<Int>> = _cupos.asStateFlow()

    init {
        val db = AppDatabase.getDatabase(application)
        usuarioRepository = UsuarioRepository(db.usuarioDao())
        viajeRepository = ViajeRepository(db.viajeDao())
        cobroRepository = CobroRepository(db.cobroDao())

        viewModelScope.launch {
            try {
                // 1. ¿Quién está logueado?
                val sesion = usuarioRepository.obtenerSesion() ?: return@launch
                _usuario.value = usuarioRepository.obtenerUsuario(sesion.idUsuario)

                // 2. Escuchar sus viajes: cada vez que cambian, se recalculan los cupos
                viajeRepository.listarPorSolicitante(sesion.idUsuario).collect { lista ->
                    _viajes.value = lista
                    calcularCupos(sesion.idUsuario)
                }
            } catch (e: Exception) {
                println("FSR: error cargando solicitante -> ${e.message}")
            }
        }
    }

    // disponibles = asignados por el admin - usados en el mes
    private suspend fun calcularCupos(idUsuario: Long) {
        val disponibles = mutableListOf<Int>()
        for (idTipo in 1..3) {
            val asignados = cobroRepository.cuposAsignados(idUsuario, idTipo, periodo)
            val usados = viajeRepository.contarUsados(idUsuario, idTipo, periodo)
            disponibles.add((asignados - usados).coerceAtLeast(0))
        }
        _cupos.value = disponibles
    }

    fun cerrarSesion(alTerminar: () -> Unit) {
        viewModelScope.launch {
            usuarioRepository.cerrarSesion()
            alTerminar()
        }
    }
}