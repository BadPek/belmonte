package com.belmonte.ms_cobros.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

// Tabla "cobros": lo que Belmonte le cobra a una empresa en un mes (PAQUETE o EXTRAS)
@Entity
@Table(name = "cobros")
@Data
@NoArgsConstructor
public class Cobro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idCobro;

    private Long idEmpresa;
    private String periodo;                  // "2026-12"
    private String tipoCobro;                // PAQUETE o EXTRAS
    private Integer monto;                   // CLP
    private String estadoPago = "PENDIENTE"; // PENDIENTE, PAGADO o ANULADO
    private LocalDate fechaEmision;
    private LocalDate fechaPago;
}
