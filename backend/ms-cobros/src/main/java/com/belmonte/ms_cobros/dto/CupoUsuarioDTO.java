package com.belmonte.ms_cobros.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Cupos que le asignaron a un trabajador en un mes, por tipo de vehículo
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CupoUsuarioDTO {
    private Integer idTipoVehiculo;
    private Integer asignados;
}
