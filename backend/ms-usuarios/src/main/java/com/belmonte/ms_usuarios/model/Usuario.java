package com.belmonte.ms_usuarios.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Tabla "usuarios" de belmonte_db. Spring convierte idRol -> id_rol, passwordHash -> password_hash
@Entity
@Table(name = "usuarios")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idUsuario;

    private Integer idRol;          // 1 ADMIN, 2 ADMIN_EMPRESA, 3 SOLICITANTE, 4 CONDUCTOR
    private Long idEmpresa;         // null para el admin de Belmonte y los conductores
    private String rut;
    private String nombres;
    private String apellidos;
    private String email;
    private String passwordHash;    // contraseña encriptada con BCrypt
    private String telefono;
    private Boolean activo = true;
}
