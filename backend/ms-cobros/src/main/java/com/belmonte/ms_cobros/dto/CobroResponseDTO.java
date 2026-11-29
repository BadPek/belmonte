package com.belmonte.ms_cobros.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CobroResponseDTO {
    private Long idCobro;
    private Long idEmpresa;
    private String periodo;
    private String tipoCobro;
    private Integer monto;
    private String estadoPago;
    private LocalDate fechaEmision;
    private LocalDate fechaPago;
}
