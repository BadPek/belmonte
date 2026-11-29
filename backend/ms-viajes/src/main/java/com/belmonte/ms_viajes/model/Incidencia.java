package com.belmonte.ms_viajes.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// Tabla "incidencias": problemas que reporta el conductor durante el viaje
@Entity
@Table(name = "incidencias")
@Data
@NoArgsConstructor
public class Incidencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idIncidencia;

    private Long idViaje;
    private Long idConductor;
    private String tipoIncidencia;     // COLISION, PANNE_MECANICA, CONGESTION_CRITICA, PASAJERO_NO_SE_PRESENTA, OTRO
    private String descripcion;
    private String fotoUrl;
    private Double latitud;
    private Double longitud;
    private LocalDateTime fechaRegistro;
}
