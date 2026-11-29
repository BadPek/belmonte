package com.example.belmonte.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.belmonte.database.AppDatabase
import com.example.belmonte.model.EstadoViaje
import com.example.belmonte.model.HistorialEstado
import com.example.belmonte.model.Rol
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

class AsignarViewModel(application: Application) : AndroidViewModel(application) {

    private val usuarioRepository: UsuarioRepository
    private val viajeRepository: ViajeRepository
    private val vehiculoRepository: VehiculoRepository

    private val _viaje = MutableStateFlow<Viaje?>(null)
    val viaje: StateFlow<Viaje?> = _viaje.asStateFlow()

    private val _conductores = MutableStateFlow<List<Usuario>>(emptyList())
    val conductores: StateFlow<List<Usuario>> = _conductores.asStateFlow()

    private val _vehiculos = MutableStateFlow<List<Vehiculo>>(emptyList())
    val vehiculos: StateFlow<List<Vehiculo>> = _vehiculos.asStateFlow()

    private val _asignado = MutableStateFlow(false)
    val asignado: StateFlow<Boolean> = _asignado.asStateFlow()

    var conductorSeleccionado by mutableStateOf<Long?>(null)
        private set
    var vehiculoSeleccionado by mutableStateOf<Long?>(null)
        private set
    var mensajeError by mutableStateOf("")
        private set

    private var idCargado: Long? = null

    init {
        val db = AppDatabase.getDatabase(application)
        usuarioRepository = UsuarioRepository(db.usuarioDao())
        viajeRepository = ViajeRepository(db.viajeDao())
        vehiculoRepository = VehiculoRepository(db.vehiculoDao())
    }

    fun cargar(idViaje: Long) {
        if (idCargado == idViaje) return
        idCargado = idViaje
        viewModelScope.launch {
            try {
                val v = viajeRepository.obtenerViaje(idViaje) ?: return@launch
                _viaje.value = v
                // Si ya estaba asignado, marcamos lo que tenía (para reasignar)
                conductorSeleccionado = v.idConductor
                vehiculoSeleccionado = v.idVehiculo

                launch {
                    usuarioRepository.listarPorRol(Rol.CONDUCTOR).collect { _conductores.value = it }
                }
                // Solo vehículos del tipo pedido y con capacidad suficiente
                vehiculoRepository.listarPorTipo(v.idTipoVehiculo).collect { lista ->
                    _vehiculos.value = lista.filter { it.capacidadPasajeros >= v.cantidadPasajeros }
                }
            } catch (e: Exception) {
                println("FSR: error cargando asignación -> ${e.message}")
            }
        }
    }

    fun seleccionarConductor(id: Long) { conductorSeleccionado = id }
    fun seleccionarVehiculo(id: Long) { vehiculoSeleccionado = id }

    fun asignar() {
        val v = _viaje.value ?: return
        val idC = conductorSeleccionado
        val idV = vehiculoSeleccionado
        if (idC == null) { mensajeError = "Selecciona un conductor"; return }
        if (idV == null) { mensajeError = "Selecciona un vehículo"; return }

        viewModelScope.launch {
            try {
                val sesion = usuarioRepository.obtenerSesion() ?: return@launch
                val conductor = _conductores.value.find { it.idUsuario == idC }
                val vehiculo = _vehiculos.value.find { it.idVehiculo == idV }
                val esReasignacion = v.estado == EstadoViaje.ASIGNADO

                viajeRepository.actualizarViaje(
                    v.copy(idConductor = idC, idVehiculo = idV, estado = EstadoViaje.ASIGNADO)
                )
                val texto = (if (esReasignacion) "Reasignado a " else "Asignado a ") +
                        "${conductor?.nombres} ${conductor?.apellidos} (${vehiculo?.patente})"
                viajeRepository.registrarEstado(
                    HistorialEstado(0, v.idViaje, EstadoViaje.ASIGNADO, sesion.idUsuario, ahora(), texto)
                )
                println("FSR: viaje ${v.idViaje} -> $texto")
                _asignado.value = true
            } catch (e: Exception) {
                mensajeError = "Error al asignar"
                println("FSR: error asignando -> ${e.message}")
            }
        }
    }

    private fun ahora(): String =
        LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
}