package com.belmonte.ms_viajes.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Lo que manda el admin para cambiar el conductor de un viaje ASIGNADO (CU-10)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReasignarRequestDTO {

    @NotNull(message = "El conductor nuevo es obligatorio")
    private Long idConductorNuevo;

    @NotNull(message = "El vehículo es obligatorio")
    private Long idVehiculo;

    @NotNull(message = "Falta el admin que reasigna")
    private Long idAdmin;

    @NotBlank(message = "El motivo es obligatorio")
    private String motivo;
}
