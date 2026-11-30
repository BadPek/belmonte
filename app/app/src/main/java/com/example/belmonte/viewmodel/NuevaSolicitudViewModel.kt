package com.example.belmonte.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.belmonte.data.model.ViajeRequest
import com.example.belmonte.data.remote.ApiError
import com.example.belmonte.database.AppDatabase
import com.example.belmonte.model.Lugar
import com.example.belmonte.model.TipoVehiculo
import com.example.belmonte.model.Usuario
import com.example.belmonte.data.repository.CobroRepository
import com.example.belmonte.data.repository.UsuarioRepository
import com.example.belmonte.data.repository.VehiculoRepository
import com.example.belmonte.data.repository.ViajeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

class NuevaSolicitudViewModel(application: Application) : AndroidViewModel(application) {

    private val usuarioRepository: UsuarioRepository
    private val viajeRepository: ViajeRepository
    private val vehiculoRepository: VehiculoRepository
    private val cobroRepository: CobroRepository

    private var usuario: Usuario? = null

    private val _tipos = MutableStateFlow<List<TipoVehiculo>>(emptyList())
    val tipos: StateFlow<List<TipoVehiculo>> = _tipos.asStateFlow()

    // Cupos disponibles este mes: 0 = Auto, 1 = Van, 2 = Camión
    private val _cupos = MutableStateFlow(listOf(0, 0, 0))
    val cupos: StateFlow<List<Int>> = _cupos.asStateFlow()

    private val _solicitudCreada = MutableStateFlow(false)
    val solicitudCreada: StateFlow<Boolean> = _solicitudCreada.asStateFlow()

    // Campos del formulario
    var tipoSeleccionado by mutableStateOf(1)
        private set
    var origen by mutableStateOf<Lugar?>(null)
        private set
    var destino by mutableStateOf<Lugar?>(null)
        private set
    var fecha by mutableStateOf(LocalDate.now().plusDays(1).toString())
        private set
    var hora by mutableStateOf("09:00")
        private set
    var nombrePasajero by mutableStateOf("")
        private set
    var telefono by mutableStateOf("")
        private set
    var cantidadPasajeros by mutableStateOf("1")
        private set
    var descripcionCarga by mutableStateOf("")
        private set
    var numeroVuelo by mutableStateOf("")
        private set
    var observaciones by mutableStateOf("")
        private set
    var mensajeError by mutableStateOf("")
        private set
    var enviando by mutableStateOf(false)
        private set

    init {
        val db = AppDatabase.getDatabase(application)
        usuarioRepository = UsuarioRepository(db.usuarioDao())
        viajeRepository = ViajeRepository(db.viajeDao())
        vehiculoRepository = VehiculoRepository(db.vehiculoDao())
        cobroRepository = CobroRepository(db.cobroDao())

        // Datos del usuario y sus cupos
        viewModelScope.launch {
            try {
                val sesion = usuarioRepository.obtenerSesion() ?: return@launch
                usuario = usuarioRepository.obtenerUsuario(sesion.idUsuario)
                nombrePasajero = usuario?.let { "${it.nombres} ${it.apellidos}" } ?: ""
                telefono = usuario?.telefono ?: ""
                val periodo = YearMonth.now().toString()
                _cupos.value = (1..3).map { idTipo -> calcularDisponibles(sesion.idUsuario, idTipo, periodo) }
            } catch (e: Exception) {
                println("FSR: error cargando formulario -> ${e.message}")
            }
        }
        // Tipos de vehículo (para km incluidos y valor km extra): se leen de Room...
        viewModelScope.launch {
            vehiculoRepository.listarTipos().collect { _tipos.value = it }
        }
        // ...y se actualizan desde ms-vehiculos (si no hay conexión, quedan los guardados)
        viewModelScope.launch {
            try { vehiculoRepository.sincronizar() } catch (e: Exception) { println("FSR: sin tipos del backend -> ${e.message}") }
        }
    }

    fun cambiarTipo(idTipo: Int) {
        tipoSeleccionado = idTipo
        // Camión: por defecto sin pasajeros (solo carga)
        if (idTipo == 3) cantidadPasajeros = "0"
        else if (cantidadPasajeros == "0") cantidadPasajeros = "1"
    }
    fun cambiarOrigen(lugar: Lugar) { origen = lugar }
    fun cambiarDestino(lugar: Lugar) { destino = lugar }
    fun cambiarFecha(nuevo: String) { fecha = nuevo }
    fun cambiarHora(nuevo: String) { hora = nuevo }
    fun cambiarNombre(nuevo: String) { nombrePasajero = nuevo }
    fun cambiarTelefono(nuevo: String) { telefono = nuevo }
    fun cambiarCantidad(nuevo: String) { cantidadPasajeros = nuevo }
    fun cambiarCarga(nuevo: String) { descripcionCarga = nuevo }
    fun cambiarVuelo(nuevo: String) { numeroVuelo = nuevo }
    fun cambiarObservaciones(nuevo: String) { observaciones = nuevo }

    // Distancia entre origen y destino (null si falta alguno)
    fun distanciaKm(): Double? {
        val o = origen ?: return null
        val d = destino ?: return null
        return calcularDistanciaKm(o.latitud, o.longitud, d.latitud, d.longitud)
    }

    fun enviarSolicitud() {
        val u = usuario ?: return
        val o = origen
        val d = destino
        val pasajeros = cantidadPasajeros.toIntOrNull()
        val tipo = _tipos.value.find { it.idTipoVehiculo == tipoSeleccionado }
        val fechaValida = runCatching { LocalDate.parse(fecha) }.getOrNull()

        // ---- Validaciones (reglas de negocio) ----
        if (o == null || d == null) { mensajeError = "Selecciona origen y destino"; return }
        if (o == d) { mensajeError = "El origen y el destino no pueden ser iguales"; return }
        if (fechaValida == null) { mensajeError = "Fecha inválida, usa AAAA-MM-DD"; return }
        if (fechaValida.isBefore(LocalDate.now())) { mensajeError = "La fecha no puede ser pasada"; return }
        if (!Regex("""\d{2}:\d{2}""").matches(hora)) { mensajeError = "Hora inválida, usa HH:MM"; return }
        if (nombrePasajero.isBlank()) { mensajeError = "Ingresa el nombre"; return }
        if (pasajeros == null) { mensajeError = "Cantidad de pasajeros inválida"; return }
        if (tipoSeleccionado == 1 && pasajeros !in 1..4) { mensajeError = "Un auto lleva de 1 a 4 pasajeros"; return }
        if (tipoSeleccionado == 2 && pasajeros !in 1..8) { mensajeError = "Una van lleva de 1 a 8 pasajeros"; return }
        if (tipoSeleccionado == 3 && pasajeros !in 0..2) { mensajeError = "El camión lleva máximo 2 acompañantes"; return }
        if (tipoSeleccionado == 3 && descripcionCarga.isBlank()) { mensajeError = "Describe la carga"; return }
        if (tipo == null) { mensajeError = "Cargando tipos, intenta de nuevo"; return }

        viewModelScope.launch {
            try {
                // ¿Le quedan cupos de ese tipo en el mes del viaje?
                val periodo = fecha.substring(0, 7)
                if (calcularDisponibles(u.idUsuario, tipoSeleccionado, periodo) <= 0) {
                    mensajeError = "No tienes cupos de ${tipo.nombre} para ese mes"
                    return@launch
                }

                // CU-02: POST /api/v1/viajes. El backend calcula distancia, km extra y cargo,
                // crea el viaje en PENDIENTE y guarda la primera fila del historial.
                enviando = true
                val creado = viajeRepository.crear(
                    ViajeRequest(
                        idSolicitante = u.idUsuario,
                        idEmpresa = u.idEmpresa ?: 0,
                        idTipoVehiculo = tipoSeleccionado,
                        nombrePasajero = nombrePasajero.trim(),
                        telefonoPasajero = telefono.ifBlank { null },
                        cantidadPasajeros = pasajeros,
                        descripcionCarga = if (tipoSeleccionado == 3) descripcionCarga.trim() else null,
                        fechaServicio = fecha,
                        horaServicio = hora,
                        direccionOrigen = o.nombre, latitudOrigen = o.latitud, longitudOrigen = o.longitud,
                        direccionDestino = d.nombre, latitudDestino = d.latitud, longitudDestino = d.longitud,
                        numeroVuelo = numeroVuelo.ifBlank { null },
                        observaciones = observaciones.ifBlank { null }
                    )
                )
                println("FSR: viaje ${creado.idViaje} creado (${creado.distanciaKm} km, extra ${creado.cargoExtra})")
                _solicitudCreada.value = true
            } catch (e: Exception) {
                // Muestra el mensaje del backend (ej: "La fecha del servicio no puede ser pasada")
                mensajeError = ApiError.mensaje(e)
                println("FSR: error creando viaje -> ${e.message}")
            } finally {
                enviando = false
            }
        }
    }

    // disponibles = asignados - usados
    private suspend fun calcularDisponibles(idUsuario: Long, idTipo: Int, periodo: String): Int {
        val asignados = cobroRepository.cuposAsignados(idUsuario, idTipo, periodo)
        val usados = viajeRepository.contarUsados(idUsuario, idTipo, periodo)
        return (asignados - usados).coerceAtLeast(0)
    }

    // Fórmula de Haversine: distancia en línea recta sobre la Tierra
    private fun calcularDistanciaKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val radioTierra = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return radioTierra * c
    }

}