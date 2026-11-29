package com.belmonte.ms_usuarios.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmpresaResponseDTO {
    private Long idEmpresa;
    private String rutEmpresa;
    private String razonSocial;
    private String giro;
    private String direccion;
    private String telefono;
    private String emailContacto;
    private Boolean activa;
}
