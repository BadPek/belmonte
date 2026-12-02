package com.example.belmonte.data.model

import com.example.belmonte.model.HistorialEstado
import com.example.belmonte.model.Incidencia
import com.example.belmonte.model.Viaje

// Lo que devuelve ms-viajes (ViajeResponseDTO.java)
data class ViajeDto(
    val idViaje: Long?,
    val idSolicitante: Long?,
    val idEmpresa: Long?,
    val idTipoVehiculo: Int?,
    val idConductor: Long?,
    val idVehiculo: Long?,
    val idEstado: Int?,
    val estado: String?,            // PENDIENTE, ASIGNADO, EN_CURSO, FINALIZADO, CANCELADO
    val nombrePasajero: String?,
    val telefonoPasajero: String?,
    val cantidadPasajeros: Int?,
    val descripcionCarga: String?,
    val fechaServicio: String?,     // "2026-12-05"
    val horaServicio: String?,      // "09:00:00"
    val direccionOrigen: String?,
    val latitudOrigen: Double?,
    val longitudOrigen: Double?,
    val direccionDestino: String?,
    val latitudDestino: Double?,
    val longitudDestino: Double?,
    val numeroVuelo: String?,
    val observaciones: String?,
    val distanciaKm: Double?,
    val kmExtra: Double?,
    val cargoExtra: Int?
)

fun ViajeDto.aEntidad() = Viaje(
    idViaje = idViaje ?: 0,
    idSolicitante = idSolicitante ?: 0,
    idEmpresa = idEmpresa ?: 0,
    idTipoVehiculo = idTipoVehiculo ?: 0,
    idConductor = idConductor,
    idVehiculo = idVehiculo,
    estado = estado ?: "",
    nombrePasajero = nombrePasajero ?: "",
    telefonoPasajero = telefonoPasajero,
    cantidadPasajeros = cantidadPasajeros ?: 0,
    descripcionCarga = descripcionCarga,
    fechaServicio = fechaServicio ?: "",
    horaServicio = (horaServicio ?: "").take(5),     // "09:00:00" -> "09:00"
    direccionOrigen = direccionOrigen ?: "",
    latitudOrigen = latitudOrigen ?: 0.0,
    longitudOrigen = longitudOrigen ?: 0.0,
    direccionDestino = direccionDestino ?: "",
    latitudDestino = latitudDestino ?: 0.0,
    longitudDestino = longitudDestino ?: 0.0,
    numeroVuelo = numeroVuelo,
    observaciones = observaciones,
    distanciaKm = distanciaKm ?: 0.0,
    kmExtra = kmExtra ?: 0.0,
    cargoExtra = cargoExtra ?: 0
)

// Lo que la app manda a POST /api/v1/viajes (el backend calcula distancia y cargo extra)
data class ViajeRequest(
    val idSolicitante: Long,
    val idEmpresa: Long,
    val idTipoVehiculo: Int,
    val nombrePasajero: String,
    val telefonoPasajero: String?,
    val cantidadPasajeros: Int,
    val descripcionCarga: String?,
    val fechaServicio: String,      // "2026-12-05"
    val horaServicio: String,       // "09:00"
    val direccionOrigen: String,
    val latitudOrigen: Double,
    val longitudOrigen: Double,
    val direccionDestino: String,
    val latitudDestino: Double,
    val longitudDestino: Double,
    val numeroVuelo: String?,
    val observaciones: String?
)

// PUT /api/v1/viajes/{id}/asignar  (CU-03)
data class AsignarRequest(
    val idConductor: Long,
    val idVehiculo: Long,
    val idUsuario: Long,            // admin que asigna
    val observacion: String?
)

// PUT /api/v1/viajes/{id}/reasignar  (CU-10)
// CU-10 A1: PUT /api/v1/viajes/{id}/liberar (sin choferes -> vuelve a PENDIENTE)
data class LiberarRequest(
    val idAdmin: Long,
    val motivo: String
)

data class ReasignarRequest(
    val idConductorNuevo: Long,
    val idVehiculo: Long,
    val idAdmin: Long,
    val motivo: String
)

// PUT /api/v1/viajes/{id}/estado  (3 = EN_CURSO, 4 = FINALIZADO, 5 = CANCELADO)
data class CambioEstadoRequest(
    val idEstado: Int,
    val idUsuario: Long,
    val observacion: String?
)

// GET /api/v1/viajes/{id}/historial
data class HistorialDto(
    val idHistorial: Long?,
    val idViaje: Long?,
    val estado: String?,
    val idUsuario: Long?,
    val fechaCambio: String?,       // "2026-12-01T10:15:00"
    val observacion: String?
)

fun HistorialDto.aEntidad() = HistorialEstado(
    idHistorial = idHistorial ?: 0,
    idViaje = idViaje ?: 0,
    estado = estado ?: "",
    idUsuario = idUsuario ?: 0,
    fechaCambio = (fechaCambio ?: "").replace('T', ' ').take(16),
    observacion = observacion
)

// GET y POST /api/v1/viajes/{id}/incidencias  (CU-08)
data class IncidenciaDto(
    val idIncidencia: Long?,
    val idViaje: Long?,
    val idConductor: Long?,
    val tipoIncidencia: String?,
    val descripcion: String?,
    val fechaRegistro: String?
)

fun IncidenciaDto.aEntidad() = Incidencia(
    idIncidencia = idIncidencia ?: 0,
    idViaje = idViaje ?: 0,
    idConductor = idConductor ?: 0,
    tipoIncidencia = tipoIncidencia ?: "",
    descripcion = descripcion ?: "",
    fechaRegistro = (fechaRegistro ?: "").replace('T', ' ').take(16)
)

data class IncidenciaRequest(
    val idConductor: Long,
    val tipoIncidencia: String,     // COLISION, PANNE_MECANICA, CONGESTION_CRITICA, PASAJERO_NO_SE_PRESENTA, OTRO
    val descripcion: String
)
