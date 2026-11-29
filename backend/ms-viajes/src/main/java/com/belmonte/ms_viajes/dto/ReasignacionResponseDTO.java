package com.belmonte.ms_viajes.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReasignacionResponseDTO {
    private Long idReasignacion;
    private Long idViaje;
    private Long idConductorAnterior;
    private Long idConductorNuevo;
    private Long idAdmin;
    private String motivo;
    private LocalDateTime fechaReasignacion;
}
