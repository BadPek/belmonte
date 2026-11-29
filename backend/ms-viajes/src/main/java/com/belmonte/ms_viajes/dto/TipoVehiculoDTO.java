package com.belmonte.ms_viajes.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.NoArgsConstructor;

// Respuesta de ms-vehiculos: GET /api/v1/tipos-vehiculo/{id}
@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class TipoVehiculoDTO {
    private Integer idTipoVehiculo;
    private String codigo;
    private String nombre;
    private String descripcion;
    private Integer kmIncluidos;
    private Integer valorKmExtra;
    private Boolean activo;
}
