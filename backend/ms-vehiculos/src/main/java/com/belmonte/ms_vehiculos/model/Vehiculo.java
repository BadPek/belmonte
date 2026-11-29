package com.belmonte.ms_vehiculos.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "vehiculos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Vehiculo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idVehiculo;

    private Integer idTipoVehiculo = 0;
    private String patente = "";
    private String marca = "";
    private String modelo = "";
    private Integer anio = 0;
    private String color = "";
    private Integer capacidadPasajeros = 0;
    private Boolean activo = true;
}