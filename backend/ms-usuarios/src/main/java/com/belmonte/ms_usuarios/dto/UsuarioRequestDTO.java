package com.belmonte.ms_usuarios.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Lo que llega al crear o actualizar un usuario
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioRequestDTO {

    @NotNull(message = "El rol es obligatorio")
    @Min(value = 1, message = "Rol inválido")
    @Max(value = 4, message = "Rol inválido")
    private Integer idRol;

    private Long idEmpresa;

    @NotBlank(message = "El RUT es obligatorio")
    private String rut;

    @NotBlank(message = "Los nombres son obligatorios")
    private String nombres;

    @NotBlank(message = "Los apellidos son obligatorios")
    private String apellidos;

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "Formato de email inválido")
    private String email;

    // Obligatoria al crear; en un PUT puede venir vacía para no cambiarla
    private String contrasena;

    @NotBlank(message = "El teléfono es obligatorio")
    private String telefono;

    private Boolean activo = true;

    // Solo para rol CONDUCTOR (4): se guardan en la tabla conductores
    private String claseLicencia;
    private LocalDate vencimientoLicencia;
}
