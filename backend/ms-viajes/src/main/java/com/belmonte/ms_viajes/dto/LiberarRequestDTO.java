package com.belmonte.ms_viajes.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// CU-10 A1: no hay choferes de reemplazo -> el admin devuelve el viaje a PENDIENTE
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LiberarRequestDTO {

    @NotNull(message = "Falta el admin que devuelve el viaje")
    private Long idAdmin;

    @NotBlank(message = "El motivo es obligatorio")
    private String motivo;
}
