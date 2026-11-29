package com.belmonte.ms_usuarios.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

// Tabla "roles": ROLE_ADMIN, ROLE_ADMIN_EMPRESA, ROLE_SOLICITANTE, ROLE_CONDUCTOR
@Entity
@Table(name = "roles")
@Data
@NoArgsConstructor
public class Rol {

    @Id
    private Integer idRol;
    private String nombre;
    private String descripcion;
}
