package com.belmonte.ms_viajes.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// Tabla "historial_estados_viaje": cada cambio de estado de un viaje (es el "Seguimiento" de la app)
@Entity
@Table(name = "historial_estados_viaje")
@Data
@NoArgsConstructor
public class HistorialEstado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idHistorial;

    private Long idViaje;
    private Integer idEstado;
    private Long idUsuario;            // quién hizo el cambio
    private LocalDateTime fechaCambio;
    private String observacion;
}
