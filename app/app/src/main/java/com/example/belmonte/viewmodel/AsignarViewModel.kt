package com.example.belmonte.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.belmonte.data.model.AsignarRequest
import com.example.belmonte.data.model.LiberarRequest
import com.example.belmonte.data.model.ReasignarRequest
import com.example.belmonte.data.remote.ApiError
import com.example.belmonte.database.AppDatabase
import com.example.belmonte.model.EstadoViaje
import com.example.belmonte.model.Incidencia
import com.example.belmonte.model.Rol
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

    // CU-08: incidencias que reportó el conductor (el admin las ve antes de reasignar)
    private val _incidencias = MutableStateFlow<List<Incidencia>>(emptyList())
    val incidencias: StateFlow<List<Incidencia>> = _incidencias.asStateFlow()

    // Texto del aviso al terminar (asignado, reasignado o devuelto a pendientes)
    var resultado by mutableStateOf("")
        private set

    private val _asignado = MutableStateFlow(false)
    val asignado: StateFlow<Boolean> = _asignado.asStateFlow()

    var conductorSeleccionado by mutableStateOf<Long?>(null)
        private set
    var vehiculoSeleccionado by mutableStateOf<Long?>(null)
        private set
    // CU-10: motivo obligatorio al reasignar (RN-12)
    var motivo by mutableStateOf("")
        private set
    var enviando by mutableStateOf(false)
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
                // Incidencias del viaje: se piden al backend y se leen desde Room
                launch {
                    try { viajeRepository.sincronizarIncidencias(idViaje) } catch (e: Exception) { }
                }
                launch {
                    viajeRepository.listarIncidencias(idViaje).collect { _incidencias.value = it }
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
    fun cambiarMotivo(nuevo: String) { motivo = nuevo }

    // Si el viaje ya tiene conductor, esta pantalla es de reasignación (CU-10)
    fun esReasignacion(): Boolean = _viaje.value?.estado == EstadoViaje.ASIGNADO

    fun asignar() {
        val v = _viaje.value ?: return
        val idC = conductorSeleccionado
        val idV = vehiculoSeleccionado
        if (idC == null) { mensajeError = "Selecciona un conductor"; return }
        if (idV == null) { mensajeError = "Selecciona un vehículo"; return }
        val reasignar = esReasignacion()
        if (reasignar && idC == v.idConductor) { mensajeError = "Elige un conductor distinto al actual"; return }
        if (reasignar && motivo.isBlank()) { mensajeError = "Escribe el motivo de la reasignación"; return }

        viewModelScope.launch {
            enviando = true
            try {
                val sesion = usuarioRepository.obtenerSesion() ?: return@launch
                val conductor = _conductores.value.find { it.idUsuario == idC }
                val vehiculo = _vehiculos.value.find { it.idVehiculo == idV }

                if (reasignar) {
                    // CU-10: PUT /api/v1/viajes/{id}/reasignar (guarda historial_reasignaciones)
                    viajeRepository.reasignar(v.idViaje, ReasignarRequest(idC, idV, sesion.idUsuario, motivo.trim()))
                } else {
                    // CU-03: PUT /api/v1/viajes/{id}/asignar (PENDIENTE -> ASIGNADO)
                    val texto = "Asignado a ${conductor?.nombres} ${conductor?.apellidos} (${vehiculo?.patente})"
                    viajeRepository.asignar(v.idViaje, AsignarRequest(idC, idV, sesion.idUsuario, texto))
                }
                println("FSR: viaje ${v.idViaje} -> conductor $idC, vehículo $idV")
                resultado = "Listo: el conductor ya lo ve en su app"
                mensajeError = ""
                _asignado.value = true
            } catch (e: Exception) {
                // Ej. 400 "El viaje ya no está PENDIENTE" (CU-03 A1)
                mensajeError = ApiError.mensaje(e)
                println("FSR: error asignando -> ${e.message}")
            } finally {
                enviando = false
            }
        }
    }

    // CU-10 A1: no hay choferes de reemplazo -> el viaje vuelve a PENDIENTE (motivo obligatorio)
    fun liberar() {
        val v = _viaje.value ?: return
        if (motivo.isBlank()) { mensajeError = "Escribe el motivo para devolverlo a pendientes"; return }
        viewModelScope.launch {
            enviando = true
            try {
                val sesion = usuarioRepository.obtenerSesion() ?: return@launch
                viajeRepository.liberar(v.idViaje, LiberarRequest(sesion.idUsuario, motivo.trim()))
                resultado = "El viaje volvió a pendientes"
                mensajeError = ""
                _asignado.value = true
            } catch (e: Exception) {
                mensajeError = ApiError.mensaje(e)
            } finally {
                enviando = false
            }
        }
    }
}
