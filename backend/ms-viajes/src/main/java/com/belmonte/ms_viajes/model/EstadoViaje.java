package com.belmonte.ms_viajes.model;

import java.util.Map;

// Ids de la tabla "estados_viaje" (fijos en el script)
public final class EstadoViaje {
    public static final int PENDIENTE = 1;
    public static final int ASIGNADO = 2;
    public static final int EN_CURSO = 3;
    public static final int FINALIZADO = 4;
    public static final int CANCELADO = 5;

    public static final Map<Integer, String> CODIGOS = Map.of(
            PENDIENTE, "PENDIENTE",
            ASIGNADO, "ASIGNADO",
            EN_CURSO, "EN_CURSO",
            FINALIZADO, "FINALIZADO",
            CANCELADO, "CANCELADO"
    );

    public static String codigo(Integer idEstado) {
        return CODIGOS.getOrDefault(idEstado, "DESCONOCIDO");
    }

    private EstadoViaje() { }
}
