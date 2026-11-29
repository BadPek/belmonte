package com.belmonte.ms_cobros.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// El admin de empresa le da cupos de una línea del paquete a un trabajador
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AsignacionRequestDTO {

    @NotNull(message = "La línea del paquete es obligatoria")
    private Long idCobroCupo;

    @NotNull(message = "El trabajador es obligatorio")
    private Long idUsuario;

    @NotNull(message = "La cantidad es obligatoria")
    @Min(value = 1, message = "La cantidad debe ser mayor a 0")
    private Integer cantidadViajes;
}
