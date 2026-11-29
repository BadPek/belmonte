package com.example.belmonte.data.model

import com.example.belmonte.model.AsignacionCupo
import com.example.belmonte.model.Cobro
import com.example.belmonte.model.CobroCupo

// GET /api/v1/cobros?idEmpresa=1
data class CobroDto(
    val idCobro: Long?,
    val idEmpresa: Long?,
    val periodo: String?,           // "2026-12"
    val tipoCobro: String?,         // PAQUETE o EXTRAS
    val monto: Int?,
    val estadoPago: String?,        // PENDIENTE, PAGADO, ANULADO
    val fechaEmision: String?
)

fun CobroDto.aEntidad() = Cobro(
    idCobro = idCobro ?: 0,
    idEmpresa = idEmpresa ?: 0,
    periodo = periodo ?: "",
    tipoCobro = tipoCobro ?: "",
    monto = monto ?: 0,
    estadoPago = estadoPago ?: "",
    fechaEmision = fechaEmision ?: ""
)

// GET /api/v1/cupos  (líneas de los paquetes: 30 auto, 20 van...)
data class CobroCupoDto(
    val idCobroCupo: Long?,
    val idCobro: Long?,
    val idTipoVehiculo: Int?,
    val cantidadViajes: Int?
)

fun CobroCupoDto.aEntidad() = CobroCupo(
    idCobroCupo = idCobroCupo ?: 0,
    idCobro = idCobro ?: 0,
    idTipoVehiculo = idTipoVehiculo ?: 0,
    cantidadViajes = cantidadViajes ?: 0
)

// GET y POST /api/v1/cupos/asignaciones  (cupos que el admin de empresa le da a un trabajador)
data class AsignacionDto(
    val idAsignacion: Long?,
    val idCobroCupo: Long?,
    val idUsuario: Long?,
    val cantidadViajes: Int?
)

fun AsignacionDto.aEntidad() = AsignacionCupo(
    idAsignacion = idAsignacion ?: 0,
    idCobroCupo = idCobroCupo ?: 0,
    idUsuario = idUsuario ?: 0,
    cantidadViajes = cantidadViajes ?: 0
)

data class AsignacionRequest(
    val idCobroCupo: Long,
    val idUsuario: Long,
    val cantidadViajes: Int
)
