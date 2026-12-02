package com.belmonte.ms_usuarios.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Respuesta del login (CU-01): el token JWT que la app manda en cada petición
// (header "Authorization: Bearer <token>") y los datos del usuario.
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponseDTO {
    private String token;
    private String tipo;            // siempre "Bearer"
    private Long expiraEnHoras;
    private UsuarioResponseDTO usuario;
}
