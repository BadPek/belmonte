package com.belmonte.ms_cobros.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CobroRequestDTO {

    @NotNull(message = "La empresa es obligatoria")
    private Long idEmpresa;

    @NotBlank(message = "El periodo es obligatorio")
    @Pattern(regexp = "\\d{4}-\\d{2}", message = "El periodo debe ser AAAA-MM")
    private String periodo;

    @NotBlank(message = "El tipo de cobro es obligatorio")
    @Pattern(regexp = "PAQUETE|EXTRAS", message = "El tipo debe ser PAQUETE o EXTRAS")
    private String tipoCobro;

    @NotNull(message = "El monto es obligatorio")
    @PositiveOrZero(message = "El monto no puede ser negativo")
    private Integer monto;
}
