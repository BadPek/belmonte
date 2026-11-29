package com.belmonte.ms_vehiculos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VehiculoRequestDTO {

    @NotNull(message = "El tipo de vehículo es obligatorio")
    private Integer idTipoVehiculo;

    @NotBlank(message = "La patente es obligatoria")
    private String patente;

    @NotBlank(message = "La marca no puede estar vacía")
    private String marca;

    @NotBlank(message = "El modelo no puede estar vacío")
    private String modelo;

    @NotNull(message = "El año es obligatorio")
    private Integer anio;

    @NotBlank(message = "El color es obligatorio")
    private String color;

    @NotNull(message = "La capacidad es obligatoria")
    private Integer capacidadPasajeros;

    private Boolean activo = true;
}