package com.belmonte.ms_cobros.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AsignacionResponseDTO {
    private Long idAsignacion;
    private Long idCobroCupo;
    private Long idUsuario;
    private Integer cantidadViajes;
    private LocalDateTime fechaAsignacion;
}
