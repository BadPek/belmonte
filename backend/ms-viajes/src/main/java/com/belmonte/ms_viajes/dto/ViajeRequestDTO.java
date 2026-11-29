package com.belmonte.ms_viajes.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

// Lo que manda la app al pedir un viaje (fecha "2026-12-03", hora "09:00")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ViajeRequestDTO {

    @NotNull(message = "El solicitante es obligatorio")
    private Long idSolicitante;

    @NotNull(message = "La empresa es obligatoria")
    private Long idEmpresa;

    @NotNull(message = "El tipo de vehículo es obligatorio")
    private Integer idTipoVehiculo;

    @NotBlank(message = "El nombre del pasajero es obligatorio")
    private String nombrePasajero;

    private String telefonoPasajero;

    @NotNull(message = "La cantidad de pasajeros es obligatoria")
    @Min(value = 0, message = "La cantidad de pasajeros no puede ser negativa")
    private Integer cantidadPasajeros;

    private String descripcionCarga;

    @NotNull(message = "La fecha es obligatoria")
    private LocalDate fechaServicio;

    @NotNull(message = "La hora es obligatoria")
    private LocalTime horaServicio;

    @NotBlank(message = "La dirección de origen es obligatoria")
    private String direccionOrigen;
    @NotNull private Double latitudOrigen;
    @NotNull private Double longitudOrigen;

    @NotBlank(message = "La dirección de destino es obligatoria")
    private String direccionDestino;
    @NotNull private Double latitudDestino;
    @NotNull private Double longitudDestino;

    private String numeroVuelo;
    private String observaciones;
}
