package com.belmonte.ms_vehiculos.exception;

// Se lanza cuando se busca algo por ID y no existe -> responde 404
public class RecursoNoEncontradoException extends RuntimeException {
    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
