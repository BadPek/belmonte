package com.example.belmonte.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.belmonte.data.model.IncidenciaRequest
import com.example.belmonte.data.remote.ApiError
import com.example.belmonte.database.AppDatabase
import com.example.belmonte.model.EstadoViaje
import com.example.belmonte.model.Incidencia
import com.example.belmonte.model.Viaje
import com.example.belmonte.data.repository.UsuarioRepository
import com.example.belmonte.data.repository.ViajeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ViajeConductorViewModel(application: Application) : AndroidViewModel(application) {

    private val usuarioRepository: UsuarioRepository
    private val viajeRepository: ViajeRepository

    private val _viaje = MutableStateFlow<Viaje?>(null)
    val viaje: StateFlow<Viaje?> = _viaje.asStateFlow()

    private val _incidencias = MutableStateFlow<List<Incidencia>>(emptyList())
    val incidencias: StateFlow<List<Incidencia>> = _incidencias.asStateFlow()

    var mensajeError by mutableStateOf("")
        private set

    private var idCargado: Long? = null

    init {
        val db = AppDatabase.getDatabase(application)
        usuarioRepository = UsuarioRepository(db.usuarioDao())
        viajeRepository = ViajeRepository(db.viajeDao())
    }

    fun cargar(idViaje: Long) {
        if (idCargado == idViaje) return
        idCargado = idViaje
        viewModelScope.launch {
            // Primero lo guardado en Room (funciona sin conexión)...
            _viaje.value = viajeRepository.obtenerViaje(idViaje)
            // ...y después lo actualizado del backend
            try {
                _viaje.value = viajeRepository.sincronizarViaje(idViaje)
                viajeRepository.sincronizarIncidencias(idViaje)
            } catch (e: Exception) {
                println("FSR: sin conexión, se muestra la copia local -> ${e.message}")
            }
        }
        viewModelScope.launch {
            viajeRepository.listarIncidencias(idViaje).collect { _incidencias.value = it }
        }
    }

    // CU-05: ASIGNADO -> EN_CURSO (id_estado 3)
    fun iniciar() = cambiarEstado(EstadoViaje.ASIGNADO, ID_EN_CURSO, "Conductor inició el viaje")

    // CU-07: EN_CURSO -> FINALIZADO (id_estado 4)
    fun finalizar() = cambiarEstado(EstadoViaje.EN_CURSO, ID_FINALIZADO, "Viaje finalizado")

    // PUT /api/v1/viajes/{id}/estado. El backend valida la transición y guarda la hora real en el historial.
    private fun cambiarEstado(desde: String, idEstadoNuevo: Int, observacion: String) {
        val v = _viaje.value ?: return
        if (v.estado != desde) return
        viewModelScope.launch {
            try {
                val sesion = usuarioRepository.obtenerSesion() ?: return@launch
                _viaje.value = viajeRepository.cambiarEstado(v.idViaje, idEstadoNuevo, sesion.idUsuario, observacion)
                mensajeError = ""
                println("FSR: viaje ${v.idViaje} $desde -> ${_viaje.value?.estado}")
            } catch (e: Exception) {
                if (ApiError.esSinConexion(e)) {
                    // CU-05 A1: sin señal -> se cambia en Room y se envía al volver la conexión
                    val sesion = usuarioRepository.obtenerSesion() ?: return@launch
                    _viaje.value = viajeRepository.cambiarEstadoSinConexion(v, idEstadoNuevo, sesion.idUsuario, observacion)
                    mensajeError = SIN_SENAL
                } else {
                    mensajeError = ApiError.mensaje(e)
                }
                println("FSR: error cambiando estado -> ${e.message}")
            }
        }
    }

    fun reportarIncidencia(tipo: String, descripcion: String, alTerminar: () -> Unit) {
        val v = _viaje.value ?: return
        if (descripcion.isBlank()) {
            mensajeError = "Describe lo que pasó"
            return
        }
        viewModelScope.launch {
            try {
                val sesion = usuarioRepository.obtenerSesion() ?: return@launch
                // CU-08: POST /api/v1/viajes/{id}/incidencias
                viajeRepository.reportarIncidencia(
                    v.idViaje, IncidenciaRequest(sesion.idUsuario, tipo, descripcion.trim())
                )
                mensajeError = ""
                alTerminar()
            } catch (e: Exception) {
                if (ApiError.esSinConexion(e)) {
                    // CU-08 A1: sin señal -> se guarda en Room y se envía al volver la conexión
                    val sesion = usuarioRepository.obtenerSesion() ?: return@launch
                    viajeRepository.reportarIncidenciaSinConexion(
                        v.idViaje, IncidenciaRequest(sesion.idUsuario, tipo, descripcion.trim())
                    )
                    alTerminar()
                    mensajeError = SIN_SENAL
                } else {
                    mensajeError = ApiError.mensaje(e)
                }
                println("FSR: error incidencia -> ${e.message}")
            }
        }
    }

    fun limpiarError() { mensajeError = "" }

    companion object {
        // id_estado de la tabla estados_viaje
        private const val ID_EN_CURSO = 3
        private const val ID_FINALIZADO = 4
        private const val SIN_SENAL =
            "Sin señal: quedó guardado en el teléfono y se enviará al recuperar la conexión (botón ⟳)"
    }
}