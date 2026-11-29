package com.belmonte.ms_vehiculos.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TipoVehiculoResponseDTO {
    private Integer idTipoVehiculo;
    private String codigo;
    private String nombre;
    private String descripcion;
    private Integer kmIncluidos;
    private Integer valorKmExtra;
    private Boolean activo;
}
