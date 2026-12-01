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
import com.example.belmonte.notificaciones.Notificaciones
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

    // Viajes asignados que ya se avisaron con notificación (para no repetir el aviso)
    private var asignadosAvisados = emptySet<Long>()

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
                val usuario = sincronizador.sincronizarTodo()
                aviso = ""
                if (usuario != null) avisarViajesAsignados(usuario.idUsuario)
            } catch (e: Exception) {
                aviso = if (ApiError.esSinConexion(e)) "Modo sin conexión: mostrando los últimos datos guardados"
                        else ApiError.mensaje(e)
                println("FSR: error sincronizando -> ${e.javaClass.simpleName}: ${e.message}")
            }
        }
    }

    // Notificación cuando el admin le asigna viajes nuevos al conductor
    private suspend fun avisarViajesAsignados(idConductor: Long) {
        val asignados = viajeRepository.listarAsignadosDeConductor(idConductor)
        val nuevos = asignados.filter { it.idViaje !in asignadosAvisados }
        if (nuevos.isNotEmpty()) {
            val texto = if (nuevos.size == 1)
                "Viaje #${nuevos[0].idViaje}: ${nuevos[0].fechaServicio} ${nuevos[0].horaServicio}, ${nuevos[0].direccionOrigen}"
            else "Tienes ${nuevos.size} viajes nuevos por iniciar"
            Notificaciones.mostrar(getApplication<Application>(), 1, "Nuevo viaje asignado", texto)
        }
        asignadosAvisados = asignados.map { it.idViaje }.toSet()
    }

    fun cerrarSesion(alTerminar: () -> Unit) {
        viewModelScope.launch {
            usuarioRepository.cerrarSesion()
            alTerminar()
        }
    }
}