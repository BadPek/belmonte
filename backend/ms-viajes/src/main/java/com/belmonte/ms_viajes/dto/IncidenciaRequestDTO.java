package com.belmonte.ms_viajes.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class IncidenciaRequestDTO {

    @NotNull(message = "El conductor es obligatorio")
    private Long idConductor;

    @NotBlank(message = "El tipo de incidencia es obligatorio")
    @Pattern(regexp = "COLISION|PANNE_MECANICA|CONGESTION_CRITICA|PASAJERO_NO_SE_PRESENTA|OTRO",
            message = "Tipo inválido: COLISION, PANNE_MECANICA, CONGESTION_CRITICA, PASAJERO_NO_SE_PRESENTA u OTRO")
    private String tipoIncidencia;

    @NotBlank(message = "La descripción es obligatoria")
    private String descripcion;

    private Double latitud;
    private Double longitud;
}
