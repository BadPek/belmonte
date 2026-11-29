package com.example.belmonte.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// Tabla "empresas": clientes que contratan los traslados.
@Entity(tableName = "empresas")
data class Empresa(
    @PrimaryKey(autoGenerate = true) val idEmpresa: Long = 0,
    val rutEmpresa: String,
    val razonSocial: String,
    val telefono: String,
    val emailContacto: String
)