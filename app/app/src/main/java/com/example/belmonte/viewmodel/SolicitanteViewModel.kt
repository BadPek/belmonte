package com.example.belmonte.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.belmonte.data.remote.ApiError
import com.example.belmonte.database.AppDatabase
import com.example.belmonte.notificaciones.Notificaciones
import com.example.belmonte.model.Usuario
import com.example.belmonte.model.Viaje
import com.example.belmonte.data.repository.CobroRepository
import com.example.belmonte.data.repository.SincronizarRepository
import com.example.belmonte.data.repository.UsuarioRepository
import com.example.belmonte.data.repository.ViajeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.YearMonth

class SolicitanteViewModel(application: Application) : AndroidViewModel(application) {

    private val usuarioRepository: UsuarioRepository
    private val viajeRepository: ViajeRepository
    private val cobroRepository: CobroRepository
    private val sincronizador: SincronizarRepository

    // Mes actual en formato "2026-10"
    private val periodo = YearMonth.now().toString()

    private val _usuario = MutableStateFlow<Usuario?>(null)
    val usuario: StateFlow<Usuario?> = _usuario.asStateFlow()

    private val _viajes = MutableStateFlow<List<Viaje>>(emptyList())
    val viajes: StateFlow<List<Viaje>> = _viajes.asStateFlow()

    // Cupos disponibles: posición 0 = Auto, 1 = Van, 2 = Camión
    private val _cupos = MutableStateFlow(listOf(0, 0, 0))
    val cupos: StateFlow<List<Int>> = _cupos.asStateFlow()

    // Mensaje si el backend no responde ("" = todo bien)
    var aviso by mutableStateOf("")
        private set

    init {
        val db = AppDatabase.getDatabase(application)
        usuarioRepository = UsuarioRepository(db.usuarioDao())
        viajeRepository = ViajeRepository(db.viajeDao())
        cobroRepository = CobroRepository(db.cobroDao())
        sincronizador = SincronizarRepository(db)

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
        refrescar()
    }

    // Pide los datos al backend y los deja en Room (las listas de arriba se actualizan solas)
    fun refrescar() {
        viewModelScope.launch {
            try {
                // Estado de cada viaje ANTES de sincronizar, para avisar lo que cambió
                val antes = _viajes.value.associate { it.idViaje to it.estado }
                sincronizador.sincronizarTodo()
                aviso = ""
                val despues = _usuario.value?.let { viajeRepository.listarPorSolicitante(it.idUsuario).first() }
                    ?: emptyList()
                despues
                    .filter { v -> antes[v.idViaje] != null && antes[v.idViaje] != v.estado }
                    .forEach { v ->
                        Notificaciones.mostrar(getApplication<Application>(), v.idViaje.toInt(),
                            "Tu viaje #${v.idViaje} cambió", "Ahora está ${v.estado.replace('_', ' ')}")
                    }
            } catch (e: Exception) {
                aviso = if (ApiError.esSinConexion(e)) "Modo sin conexión: mostrando los últimos datos guardados"
                        else ApiError.mensaje(e)
                println("FSR: error sincronizando -> ${e.message}")
            }
            // Los cupos dependen de los paquetes y asignaciones recién bajados
            _usuario.value?.let { calcularCupos(it.idUsuario) }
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