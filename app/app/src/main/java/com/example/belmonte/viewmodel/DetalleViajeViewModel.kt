package com.example.belmonte.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.belmonte.data.remote.ApiError
import com.example.belmonte.database.AppDatabase
import com.example.belmonte.model.EstadoViaje
import com.example.belmonte.model.HistorialEstado
import com.example.belmonte.model.Usuario
import com.example.belmonte.model.Vehiculo
import com.example.belmonte.model.Viaje
import com.example.belmonte.data.repository.UsuarioRepository
import com.example.belmonte.data.repository.VehiculoRepository
import com.example.belmonte.data.repository.ViajeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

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

    var mensajeError by mutableStateOf("")
        private set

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
        viewModelScope.launch {
            mostrar(viajeRepository.obtenerViaje(idViaje))      // 1. copia local (Room)
            try {
                // 2. CU-09: estado actual e historial desde el backend
                mostrar(viajeRepository.sincronizarViaje(idViaje))
                viajeRepository.sincronizarHistorial(idViaje)
            } catch (e: Exception) {
                println("FSR: sin conexión, se muestra la copia local -> ${e.message}")
            }
        }
        viewModelScope.launch {
            viajeRepository.listarHistorial(idViaje).collect { _historial.value = it }
        }
    }

    // RN-11: los datos del chofer solo se muestran si el viaje ya tiene conductor asignado
    private suspend fun mostrar(v: Viaje?) {
        _viaje.value = v
        _conductor.value = v?.idConductor?.let { id ->
            usuarioRepository.obtenerUsuario(id)
                ?: runCatching { usuarioRepository.obtenerUsuarioRemoto(id) }.getOrNull()
        }
        _vehiculo.value = v?.idVehiculo?.let { vehiculoRepository.obtenerVehiculo(it) }
    }

    // Solo se puede cancelar si está PENDIENTE o ASIGNADO
    fun cancelar() {
        val v = _viaje.value ?: return
        if (v.estado != EstadoViaje.PENDIENTE && v.estado != EstadoViaje.ASIGNADO) return
        viewModelScope.launch {
            try {
                val sesion = usuarioRepository.obtenerSesion() ?: return@launch
                // PUT /api/v1/viajes/{id}/estado con id_estado 5 (CANCELADO)
                mostrar(viajeRepository.cambiarEstado(v.idViaje, ID_CANCELADO, sesion.idUsuario, "Cancelado por el solicitante"))
                viajeRepository.sincronizarHistorial(v.idViaje)
                mensajeError = ""
                println("FSR: viaje ${v.idViaje} cancelado")
            } catch (e: Exception) {
                mensajeError = ApiError.mensaje(e)
                println("FSR: error cancelando -> ${e.message}")
            }
        }
    }

    companion object {
        private const val ID_CANCELADO = 5
    }
}