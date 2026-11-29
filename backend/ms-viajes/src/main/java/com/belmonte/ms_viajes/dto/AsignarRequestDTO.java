package com.belmonte.ms_viajes.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Lo que manda el admin de Belmonte para asignar (o reasignar) un viaje
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AsignarRequestDTO {

    @NotNull(message = "El conductor es obligatorio")
    private Long idConductor;

    @NotNull(message = "El vehículo es obligatorio")
    private Long idVehiculo;

    @NotNull(message = "Falta el usuario que asigna")
    private Long idUsuario;

    private String observacion;
}
