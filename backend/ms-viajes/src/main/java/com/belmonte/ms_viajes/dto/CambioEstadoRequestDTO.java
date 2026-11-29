package com.belmonte.ms_viajes.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Iniciar (3), finalizar (4) o cancelar (5) un viaje
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CambioEstadoRequestDTO {

    @NotNull(message = "El nuevo estado es obligatorio")
    @Min(value = 3, message = "Estado inválido")
    @Max(value = 5, message = "Estado inválido")
    private Integer idEstado;

    @NotNull(message = "Falta el usuario que hace el cambio")
    private Long idUsuario;

    private String observacion;
}
