package com.example.belmonte.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// Tabla "cobros": lo que Belmonte le cobra a cada empresa por mes.
@Entity(tableName = "cobros")
data class Cobro(
    @PrimaryKey(autoGenerate = true) val idCobro: Long = 0,
    val idEmpresa: Long,
    val periodo: String,      // "2026-10"
    val tipoCobro: String,    // PAQUETE o EXTRAS
    val monto: Int,
    val estadoPago: String,   // PENDIENTE, PAGADO, ANULADO
    val fechaEmision: String
)