package com.belmonte.ms_usuarios.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

// Tabla "conductores": datos propios del chofer, 1 a 1 con usuarios (mismo id).
// Se crea junto con el usuario cuando el rol es CONDUCTOR (si no, no se le pueden asignar viajes).
@Entity
@Table(name = "conductores")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Conductor {

    @Id
    private Long idConductor;           // = usuarios.id_usuario (no es autoincremental)
    private String claseLicencia;       // A2, A3, A4...
    private LocalDate vencimientoLicencia;
    private String fotoUrl;
    private Boolean disponible = true;
}
