package com.belmonte.ms_cobros.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Una línea de un paquete: tipo de vehículo + cantidad de viajes
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CobroCupoDTO {
    private Long idCobroCupo;
    private Long idCobro;

    @NotNull(message = "El tipo de vehículo es obligatorio")
    private Integer idTipoVehiculo;

    @NotNull(message = "La cantidad es obligatoria")
    @Min(value = 1, message = "La cantidad debe ser mayor a 0")
    private Integer cantidadViajes;
}
