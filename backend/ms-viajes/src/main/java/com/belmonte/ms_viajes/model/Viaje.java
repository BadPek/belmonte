package com.belmonte.ms_viajes.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

// Tabla "viajes": la entidad central (Spring convierte idSolicitante -> id_solicitante, etc.)
@Entity
@Table(name = "viajes")
@Data
@NoArgsConstructor
public class Viaje {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idViaje;

    private Long idSolicitante;
    private Long idEmpresa;
    private Integer idTipoVehiculo;       // 1 AUTO, 2 VAN, 3 CAMION
    private Long idConductor;             // null mientras está PENDIENTE
    private Long idVehiculo;
    private Integer idEstado = EstadoViaje.PENDIENTE;

    private String nombrePasajero;
    private String telefonoPasajero;
    private Integer cantidadPasajeros = 1;
    private String descripcionCarga;      // solo camión

    private LocalDate fechaServicio;
    private LocalTime horaServicio;

    private String direccionOrigen;
    private Double latitudOrigen;
    private Double longitudOrigen;
    private String direccionDestino;
    private Double latitudDestino;
    private Double longitudDestino;

    private String numeroVuelo;
    private String observaciones;

    private Double distanciaKm = 0.0;     // Haversine
    private Double kmExtra = 0.0;         // km sobre el tope del tipo
    private Integer cargoExtra = 0;       // CLP, se cobra a la empresa a fin de mes
}
