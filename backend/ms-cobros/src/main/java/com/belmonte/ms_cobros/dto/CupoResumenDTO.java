package com.belmonte.ms_cobros.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Pantalla del admin de empresa: por tipo, cuántos compró, cuántos repartió y cuántos quedan
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CupoResumenDTO {
    private Long idCobroCupo;
    private Integer idTipoVehiculo;
    private Integer contratados;
    private Integer repartidos;
    private Integer porRepartir;
}
