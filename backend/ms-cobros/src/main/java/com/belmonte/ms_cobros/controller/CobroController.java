package com.belmonte.ms_cobros.controller;

import com.belmonte.ms_cobros.dto.CobroCupoDTO;
import com.belmonte.ms_cobros.dto.CobroRequestDTO;
import com.belmonte.ms_cobros.dto.CobroResponseDTO;
import com.belmonte.ms_cobros.service.CobroService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/cobros")
public class CobroController {

    private final CobroService cobroService;

    public CobroController(CobroService cobroService) {
        this.cobroService = cobroService;
    }

    @PostMapping
    public ResponseEntity<CobroResponseDTO> crearCobro(@Valid @RequestBody CobroRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cobroService.crear(request));
    }

    // GET /api/v1/cobros · ?idEmpresa=1 · ?idEmpresa=1&periodo=2026-12
    @GetMapping
    public ResponseEntity<List<CobroResponseDTO>> listarCobros(
            @RequestParam(required = false) Long idEmpresa,
            @RequestParam(required = false) String periodo) {
        return ResponseEntity.ok(cobroService.listar(idEmpresa, periodo));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CobroResponseDTO> obtenerCobroPorId(@PathVariable Long id) {
        return ResponseEntity.ok(cobroService.buscarPorId(id));
    }

    @PutMapping("/{id}/pagar")
    public ResponseEntity<CobroResponseDTO> pagarCobro(@PathVariable Long id) {
        return ResponseEntity.ok(cobroService.pagar(id));
    }

    // Qué incluye el paquete (líneas por tipo de vehículo)
    @GetMapping("/{id}/cupos")
    public ResponseEntity<List<CobroCupoDTO>> listarCupos(@PathVariable Long id) {
        return ResponseEntity.ok(cobroService.listarCupos(id));
    }

    @PostMapping("/{id}/cupos")
    public ResponseEntity<CobroCupoDTO> agregarCupo(@PathVariable Long id, @Valid @RequestBody CobroCupoDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cobroService.agregarCupo(id, request));
    }
}
