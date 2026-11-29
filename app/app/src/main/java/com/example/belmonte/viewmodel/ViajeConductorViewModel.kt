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
import com.example.belmonte.model.Incidencia
import com.example.belmonte.model.Viaje
import com.example.belmonte.repository.UsuarioRepository
import com.example.belmonte.repository.ViajeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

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
        viewModelScope.launch { _viaje.value = viajeRepository.obtenerViaje(idViaje) }
        viewModelScope.launch {
            viajeRepository.listarIncidencias(idViaje).collect { _incidencias.value = it }
        }
    }

    // ASIGNADO -> EN_CURSO
    fun iniciar() = cambiarEstado(EstadoViaje.ASIGNADO, EstadoViaje.EN_CURSO, "Conductor inició el viaje")

    // EN_CURSO -> FINALIZADO
    fun finalizar() = cambiarEstado(EstadoViaje.EN_CURSO, EstadoViaje.FINALIZADO, "Viaje finalizado")

    // Cambia el estado solo si el viaje está en el estado esperado
    private fun cambiarEstado(desde: String, hacia: String, observacion: String) {
        val v = _viaje.value ?: return
        if (v.estado != desde) return
        viewModelScope.launch {
            try {
                val sesion = usuarioRepository.obtenerSesion() ?: return@launch
                val actualizado = v.copy(estado = hacia)
                viajeRepository.actualizarViaje(actualizado)
                viajeRepository.registrarEstado(
                    HistorialEstado(0, v.idViaje, hacia, sesion.idUsuario, ahora(), observacion)
                )
                _viaje.value = actualizado
                println("FSR: viaje ${v.idViaje} $desde -> $hacia")
            } catch (e: Exception) {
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
                viajeRepository.registrarIncidencia(
                    Incidencia(0, v.idViaje, sesion.idUsuario, tipo, descripcion.trim(), ahora())
                )
                mensajeError = ""
                alTerminar()
            } catch (e: Exception) {
                mensajeError = "Error al reportar"
                println("FSR: error incidencia -> ${e.message}")
            }
        }
    }

    fun limpiarError() { mensajeError = "" }

    private fun ahora(): String =
        LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
}