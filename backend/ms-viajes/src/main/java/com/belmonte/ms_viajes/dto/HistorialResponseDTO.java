package com.belmonte.ms_viajes.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HistorialResponseDTO {
    private Long idHistorial;
    private Long idViaje;
    private Integer idEstado;
    private String estado;
    private Long idUsuario;
    private LocalDateTime fechaCambio;
    private String observacion;
}
