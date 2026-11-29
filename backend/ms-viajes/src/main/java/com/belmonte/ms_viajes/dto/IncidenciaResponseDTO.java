package com.belmonte.ms_viajes.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class IncidenciaResponseDTO {
    private Long idIncidencia;
    private Long idViaje;
    private Long idConductor;
    private String tipoIncidencia;
    private String descripcion;
    private Double latitud;
    private Double longitud;
    private LocalDateTime fechaRegistro;
}
