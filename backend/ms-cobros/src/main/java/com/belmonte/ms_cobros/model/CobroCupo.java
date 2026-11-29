package com.belmonte.ms_cobros.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

// Tabla "cobro_cupos": qué incluye cada paquete (ej. 30 viajes en auto)
@Entity
@Table(name = "cobro_cupos")
@Data
@NoArgsConstructor
public class CobroCupo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idCobroCupo;

    private Long idCobro;
    private Integer idTipoVehiculo;
    private Integer cantidadViajes;
}
