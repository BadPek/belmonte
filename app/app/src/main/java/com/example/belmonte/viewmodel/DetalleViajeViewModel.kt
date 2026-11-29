package com.example.belmonte.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.belmonte.database.AppDatabase
import com.example.belmonte.model.EstadoViaje
import com.example.belmonte.model.HistorialEstado
import com.example.belmonte.model.Usuario
import com.example.belmonte.model.Vehiculo
import com.example.belmonte.model.Viaje
import com.example.belmonte.repository.UsuarioRepository
import com.example.belmonte.repository.VehiculoRepository
import com.example.belmonte.repository.ViajeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class DetalleViajeViewModel(application: Application) : AndroidViewModel(application) {

    private val usuarioRepository: UsuarioRepository
    private val viajeRepository: ViajeRepository
    private val vehiculoRepository: VehiculoRepository

    private val _viaje = MutableStateFlow<Viaje?>(null)
    val viaje: StateFlow<Viaje?> = _viaje.asStateFlow()

    private val _conductor = MutableStateFlow<Usuario?>(null)
    val conductor: StateFlow<Usuario?> = _conductor.asStateFlow()

    private val _vehiculo = MutableStateFlow<Vehiculo?>(null)
    val vehiculo: StateFlow<Vehiculo?> = _vehiculo.asStateFlow()

    private val _historial = MutableStateFlow<List<HistorialEstado>>(emptyList())
    val historial: StateFlow<List<HistorialEstado>> = _historial.asStateFlow()

    private var idCargado: Long? = null

    init {
        val db = AppDatabase.getDatabase(application)
        usuarioRepository = UsuarioRepository(db.usuarioDao())
        viajeRepository = ViajeRepository(db.viajeDao())
        vehiculoRepository = VehiculoRepository(db.vehiculoDao())
    }

    // La pantalla llama a esto con el id que viene en la ruta
    fun cargar(idViaje: Long) {
        if (idCargado == idViaje) return   // ya está cargado, no repetir
        idCargado = idViaje
        viewModelScope.launch { refrescar(idViaje) }
        viewModelScope.launch {
            viajeRepository.listarHistorial(idViaje).collect { _historial.value = it }
        }
    }

    private suspend fun refrescar(idViaje: Long) {
        try {
            val v = viajeRepository.obtenerViaje(idViaje)
            _viaje.value = v
            // Si tiene conductor y vehículo asignados, los buscamos
            _conductor.value = v?.idConductor?.let { usuarioRepository.obtenerUsuario(it) }
            _vehiculo.value = v?.idVehiculo?.let { vehiculoRepository.obtenerVehiculo(it) }
        } catch (e: Exception) {
            println("FSR: error cargando detalle -> ${e.message}")
        }
    }

    // Solo se puede cancelar si está PENDIENTE o ASIGNADO
    fun cancelar() {
        val v = _viaje.value ?: return
        if (v.estado != EstadoViaje.PENDIENTE && v.estado != EstadoViaje.ASIGNADO) return
        viewModelScope.launch {
            try {
                val sesion = usuarioRepository.obtenerSesion() ?: return@launch
                viajeRepository.actualizarViaje(v.copy(estado = EstadoViaje.CANCELADO))
                viajeRepository.registrarEstado(
                    HistorialEstado(0, v.idViaje, EstadoViaje.CANCELADO, sesion.idUsuario, ahora(), "Cancelado por el solicitante")
                )
                refrescar(v.idViaje)
                println("FSR: viaje ${v.idViaje} cancelado")
            } catch (e: Exception) {
                println("FSR: error cancelando -> ${e.message}")
            }
        }
    }

    private fun ahora(): String =
        LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
}