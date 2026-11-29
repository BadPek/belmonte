package com.example.belmonte.model

object Rol{
    const val ADMIN = "ROLE_ADMIN" // recepcionista de belmonte
    const val ADMIN_EMPRESA = "ROLE_ADMIN_EMPRESA" // admin de la empresa cliente
    const val SOLICITANTE = "ROLE_SOLICITANTE" // trabajdor que pide viajes
    const val CONDUCTOR = "ROLE_CONDUCTOR" // chofer de belmonte
}

object EstadoViaje {
    const val PENDIENTE = "PENDIENTE"
    const val ASIGNADO = "ASIGNADO"
    const val EN_CURSO = "EN_CURSO"
    const val FINALIZADO = "FINALIZADO"
    const val CANCELADO = "CANCELADO"
}