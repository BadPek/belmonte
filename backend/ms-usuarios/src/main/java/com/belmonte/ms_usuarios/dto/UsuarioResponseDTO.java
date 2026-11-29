package com.belmonte.ms_usuarios.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Lo que se devuelve de un usuario. Nunca incluye la contraseña.
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioResponseDTO {
    private Long idUsuario;
    private Integer idRol;
    private String rol;          // nombre del rol, ej. ROLE_SOLICITANTE (la app lo usa para navegar)
    private Long idEmpresa;
    private String rut;
    private String nombres;
    private String apellidos;
    private String email;
    private String telefono;
    private Boolean activo;
}
