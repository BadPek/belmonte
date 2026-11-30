package com.example.belmonte.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.belmonte.data.remote.ApiError
import com.example.belmonte.database.AppDatabase
import com.example.belmonte.model.Cobro
import com.example.belmonte.model.CupoResumen
import com.example.belmonte.model.Empresa
import com.example.belmonte.model.Usuario
import com.example.belmonte.model.Viaje
import com.example.belmonte.data.repository.CobroRepository
import com.example.belmonte.data.repository.SincronizarRepository
import com.example.belmonte.data.repository.UsuarioRepository
import com.example.belmonte.data.repository.ViajeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.YearMonth

class EmpresaViewModel(application: Application) : AndroidViewModel(application) {

    private val usuarioRepository: UsuarioRepository
    private val viajeRepository: ViajeRepository
    private val cobroRepository: CobroRepository
    private val sincronizador: SincronizarRepository

    val periodo: String = YearMonth.now().toString()   // "2026-10"

    private val _empresa = MutableStateFlow<Empresa?>(null)
    val empresa: StateFlow<Empresa?> = _empresa.asStateFlow()

    private val _resumen = MutableStateFlow<List<CupoResumen>>(emptyList())
    val resumen: StateFlow<List<CupoResumen>> = _resumen.asStateFlow()

    private val _trabajadores = MutableStateFlow<List<Usuario>>(emptyList())
    val trabajadores: StateFlow<List<Usuario>> = _trabajadores.asStateFlow()

    private val _cobros = MutableStateFlow<List<Cobro>>(emptyList())
    val cobros: StateFlow<List<Cobro>> = _cobros.asStateFlow()

    private val _viajes = MutableStateFlow<List<Viaje>>(emptyList())
    val viajes: StateFlow<List<Viaje>> = _viajes.asStateFlow()

    var mensajeError by mutableStateOf("")
        private set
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
                val sesion = usuarioRepository.obtenerSesion() ?: return@launch
                val usuario = usuarioRepository.obtenerUsuario(sesion.idUsuario) ?: return@launch
                val idEmpresa = usuario.idEmpresa ?: return@launch
                _empresa.value = usuarioRepository.obtenerEmpresa(idEmpresa)

                // Cuatro listas "vivas" de SU empresa
                launch { cobroRepository.resumenCupos(idEmpresa, periodo).collect { _resumen.value = it } }
                launch { usuarioRepository.listarPorEmpresa(idEmpresa).collect { _trabajadores.value = it } }
                launch { cobroRepository.listarCobros(idEmpresa).collect { _cobros.value = it } }
                launch { viajeRepository.listarPorEmpresa(idEmpresa).collect { _viajes.value = it } }
            } catch (e: Exception) {
                println("FSR: error cargando empresa -> ${e.message}")
            }
        }
        refrescar()
    }

    // Pide los datos al backend y los deja en Room (las listas de arriba se actualizan solas)
    fun refrescar() {
        viewModelScope.launch {
            try {
                sincronizador.sincronizarTodo()
                aviso = ""
            } catch (e: Exception) {
                aviso = if (ApiError.esSinConexion(e)) "Modo sin conexión: mostrando los últimos datos guardados"
                        else ApiError.mensaje(e)
                println("FSR: error sincronizando -> ${e.message}")
            }
        }
    }

    // Darle cupos de un tipo a un trabajador
    fun repartir(idUsuario: Long?, idTipo: Int, cantidadTexto: String, alTerminar: () -> Unit) {
        val cantidad = cantidadTexto.toIntOrNull()
        val r = _resumen.value.find { it.idTipoVehiculo == idTipo }

        if (idUsuario == null) { mensajeError = "Elige un trabajador"; return }
        if (r == null) { mensajeError = "La empresa no compró cupos de ese tipo"; return }
        if (cantidad == null || cantidad <= 0) { mensajeError = "Cantidad inválida"; return }
        val porRepartir = r.contratados - r.repartidos
        if (cantidad > porRepartir) { mensajeError = "Solo quedan $porRepartir cupos por repartir"; return }

        viewModelScope.launch {
            try {
                // POST /api/v1/cupos/asignaciones. Si el trabajador ya tenía cupos de ese paquete,
                // el backend los suma; si no, crea la asignación. Lo que responde queda en Room.
                cobroRepository.asignarCupos(r.idCobroCupo, idUsuario, cantidad)
                mensajeError = ""
                println("FSR: $cantidad cupos tipo $idTipo -> usuario $idUsuario")
                alTerminar()
            } catch (e: Exception) {
                mensajeError = ApiError.mensaje(e)
                println("FSR: error repartiendo -> ${e.message}")
            }
        }
    }

    fun limpiarError() { mensajeError = "" }

    fun cerrarSesion(alTerminar: () -> Unit) {
        viewModelScope.launch {
            usuarioRepository.cerrarSesion()
            alTerminar()
        }
    }
}