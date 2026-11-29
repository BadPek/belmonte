package com.belmonte.ms_viajes.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ViajeResponseDTO {
    private Long idViaje;
    private Long idSolicitante;
    private Long idEmpresa;
    private Integer idTipoVehiculo;
    private Long idConductor;
    private Long idVehiculo;
    private Integer idEstado;
    private String estado;              // PENDIENTE, ASIGNADO... (la app lo usa tal cual)
    private String nombrePasajero;
    private String telefonoPasajero;
    private Integer cantidadPasajeros;
    private String descripcionCarga;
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
    private Double distanciaKm;
    private Double kmExtra;
    private Integer cargoExtra;
}
