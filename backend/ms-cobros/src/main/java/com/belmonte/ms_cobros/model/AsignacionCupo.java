package com.belmonte.ms_cobros.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// Tabla "asignaciones_cupo": cuántos cupos le dio el admin de empresa a cada trabajador
@Entity
@Table(name = "asignaciones_cupo")
@Data
@NoArgsConstructor
public class AsignacionCupo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idAsignacion;

    private Long idCobroCupo;
    private Long idUsuario;
    private Integer cantidadViajes;
    private LocalDateTime fechaAsignacion;
}
