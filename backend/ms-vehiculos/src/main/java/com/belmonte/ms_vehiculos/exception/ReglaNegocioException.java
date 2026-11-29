package com.belmonte.ms_vehiculos.exception;

// Se lanza cuando no se cumple una regla del negocio (ej. cambio de estado inválido) -> responde 400
public class ReglaNegocioException extends RuntimeException {
    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
