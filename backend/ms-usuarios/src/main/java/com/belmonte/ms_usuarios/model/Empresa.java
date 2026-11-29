package com.belmonte.ms_usuarios.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

// Tabla "empresas": las empresas cliente de Belmonte
@Entity
@Table(name = "empresas")
@Data
@NoArgsConstructor
public class Empresa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idEmpresa;

    private String rutEmpresa;
    private String razonSocial;
    private String giro;
    private String direccion;
    private String telefono;
    private String emailContacto;
    private Boolean activa = true;
}
