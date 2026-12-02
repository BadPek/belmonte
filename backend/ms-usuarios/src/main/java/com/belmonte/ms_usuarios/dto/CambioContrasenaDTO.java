package com.belmonte.ms_usuarios.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// PUT /api/v1/usuarios/{id}/contrasena
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CambioContrasenaDTO {

    @NotBlank(message = "Escribe tu contraseña actual")
    private String actual;

    @NotBlank(message = "Escribe la contraseña nueva")
    @Size(min = 8, message = "La contraseña nueva debe tener al menos 8 caracteres")
    private String nueva;
}
