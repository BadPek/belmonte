package com.belmonte.ms_viajes.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.NoArgsConstructor;

// Respuesta de ms-vehiculos: GET /api/v1/vehiculos/{id}
@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class VehiculoDTO {
    private Long idVehiculo;
    private Integer idTipoVehiculo;
    private String patente;
    private String marca;
    private String modelo;
    private Integer anio;
    private String color;
    private Integer capacidadPasajeros;
    private Boolean activo;
}
