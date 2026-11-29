package com.belmonte.ms_viajes.exception;

// Otro microservicio no respondió (ej. ms-vehiculos apagado) -> responde 503
public class ServicioNoDisponibleException extends RuntimeException {
    public ServicioNoDisponibleException(String mensaje) {
        super(mensaje);
    }
}
