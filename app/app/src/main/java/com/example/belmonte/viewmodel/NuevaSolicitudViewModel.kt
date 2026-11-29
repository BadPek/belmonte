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
import com.example.belmonte.model.Lugar
import com.example.belmonte.model.TipoVehiculo
import com.example.belmonte.model.Usuario
import com.example.belmonte.model.Viaje
import com.example.belmonte.repository.CobroRepository
import com.example.belmonte.repository.UsuarioRepository
import com.example.belmonte.repository.VehiculoRepository
import com.example.belmonte.repository.ViajeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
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
        // Tipos de vehículo (para km incluidos y valor km extra)
        viewModelScope.launch {
            vehiculoRepository.listarTipos().collect { _tipos.value = it }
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
        if (tipoSeleccionado == 2 && pasajeros !in 1..12) { mensajeError = "Una van lleva de 1 a 12 pasajeros"; return }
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

                // Km extra y cargo (se cobra a la empresa a fin de mes)
                val distancia = redondear(calcularDistanciaKm(o.latitud, o.longitud, d.latitud, d.longitud))
                val kmExtra = redondear((distancia - tipo.kmIncluidos).coerceAtLeast(0.0))
                val cargoExtra = (kmExtra * tipo.valorKmExtra).roundToInt()

                val idNuevo = viajeRepository.crearViaje(
                    Viaje(
                        idSolicitante = u.idUsuario,
                        idEmpresa = u.idEmpresa ?: 0,
                        idTipoVehiculo = tipoSeleccionado,
                        estado = EstadoViaje.PENDIENTE,
                        nombrePasajero = nombrePasajero.trim(),
                        telefonoPasajero = telefono.ifBlank { null },
                        cantidadPasajeros = pasajeros,
                        descripcionCarga = if (tipoSeleccionado == 3) descripcionCarga.trim() else null,
                        fechaServicio = fecha,
                        horaServicio = hora,
                        direccionOrigen = o.nombre, latitudOrigen = o.latitud, longitudOrigen = o.longitud,
                        direccionDestino = d.nombre, latitudDestino = d.latitud, longitudDestino = d.longitud,
                        numeroVuelo = numeroVuelo.ifBlank { null },
                        observaciones = observaciones.ifBlank { null },
                        distanciaKm = distancia,
                        kmExtra = kmExtra,
                        cargoExtra = cargoExtra
                    )
                )

                // Primer registro del historial
                viajeRepository.registrarEstado(
                    HistorialEstado(0, idNuevo, EstadoViaje.PENDIENTE, u.idUsuario, ahora(), "Solicitud creada")
                )
                println("FSR: viaje $idNuevo creado ($distancia km, extra $cargoExtra)")
                _solicitudCreada.value = true
            } catch (e: Exception) {
                mensajeError = "Error al crear la solicitud"
                println("FSR: error creando viaje -> ${e.message}")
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

    private fun redondear(valor: Double): Double = (valor * 100).roundToInt() / 100.0

    private fun ahora(): String =
        LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
}