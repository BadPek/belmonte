package com.belmonte.ms_vehiculos.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

// Tabla "tipos_vehiculo": AUTO, VAN, CAMION con su tope de km y valor del km extra
@Entity
@Table(name = "tipos_vehiculo")
@Data
@NoArgsConstructor
public class TipoVehiculo {

    @Id
    private Integer idTipoVehiculo;   // 1 AUTO, 2 VAN, 3 CAMION (fijos, no autogenerados)
    private String codigo;
    private String nombre;
    private String descripcion;
    private Integer kmIncluidos;      // km incluidos en 1 cupo
    private Integer valorKmExtra;     // CLP por cada km sobre el tope
    private Boolean activo = true;
}
