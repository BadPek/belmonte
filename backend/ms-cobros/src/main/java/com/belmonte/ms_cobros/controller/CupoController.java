package com.belmonte.ms_cobros.controller;

import com.belmonte.ms_cobros.dto.*;
import com.belmonte.ms_cobros.service.CupoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/cupos")
public class CupoController {

    private final CupoService cupoService;

    public CupoController(CupoService cupoService) {
        this.cupoService = cupoService;
    }

    // Todas las líneas de paquetes
    @GetMapping
    public ResponseEntity<List<CobroCupoDTO>> listarLineas() {
        return ResponseEntity.ok(cupoService.listarLineas());
    }

    // GET /api/v1/cupos/resumen?idEmpresa=1&periodo=2026-12
    @GetMapping("/resumen")
    public ResponseEntity<List<CupoResumenDTO>> resumenEmpresa(
            @RequestParam Long idEmpresa,
            @RequestParam String periodo) {
        return ResponseEntity.ok(cupoService.resumenEmpresa(idEmpresa, periodo));
    }

    // GET /api/v1/cupos/usuario/3?periodo=2026-12
    @GetMapping("/usuario/{idUsuario}")
    public ResponseEntity<List<CupoUsuarioDTO>> cuposUsuario(
            @PathVariable Long idUsuario,
            @RequestParam String periodo) {
        return ResponseEntity.ok(cupoService.cuposUsuario(idUsuario, periodo));
    }

    // GET /api/v1/cupos/asignaciones · ?idUsuario=3
    @GetMapping("/asignaciones")
    public ResponseEntity<List<AsignacionResponseDTO>> listarAsignaciones(
            @RequestParam(required = false) Long idUsuario) {
        return ResponseEntity.ok(cupoService.listarAsignaciones(idUsuario));
    }

    // El admin de empresa reparte cupos a un trabajador
    @PostMapping("/asignaciones")
    public ResponseEntity<AsignacionResponseDTO> asignarCupos(@Valid @RequestBody AsignacionRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cupoService.asignar(request));
    }
}
