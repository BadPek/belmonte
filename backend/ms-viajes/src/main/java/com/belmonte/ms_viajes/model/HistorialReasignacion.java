package com.belmonte.ms_viajes.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// Tabla "historial_reasignaciones": cada cambio de conductor que hace el admin (CU-10)
@Entity
@Table(name = "historial_reasignaciones")
@Data
@NoArgsConstructor
public class HistorialReasignacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idReasignacion;

    private Long idViaje;
    private Long idConductorAnterior;
    private Long idConductorNuevo;
    private Long idAdmin;              // admin que hizo el cambio (RN-12)
    private String motivo;             // obligatorio (RN-12)
    private LocalDateTime fechaReasignacion;
}
