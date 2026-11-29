package com.belmonte.ms_vehiculos.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VehiculoResponseDTO {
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