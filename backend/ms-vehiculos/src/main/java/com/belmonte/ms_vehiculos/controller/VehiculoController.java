package com.belmonte.ms_vehiculos.controller;

import com.belmonte.ms_vehiculos.dto.VehiculoRequestDTO;
import com.belmonte.ms_vehiculos.dto.VehiculoResponseDTO;
import com.belmonte.ms_vehiculos.service.VehiculoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/vehiculos")
public class VehiculoController {

    private final VehiculoService vehiculoService;

    public VehiculoController(VehiculoService vehiculoService) {
        this.vehiculoService = vehiculoService;
    }

    @PostMapping
    public ResponseEntity<VehiculoResponseDTO> crearVehiculo(@Valid @RequestBody VehiculoRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(vehiculoService.crear(request));
    }

    // GET /api/v1/vehiculos  ·  ?idTipoVehiculo=3 (solo camiones)
    @GetMapping
    public ResponseEntity<List<VehiculoResponseDTO>> listarVehiculos(
            @RequestParam(required = false) Integer idTipoVehiculo) {
        return ResponseEntity.ok(vehiculoService.listar(idTipoVehiculo));
    }

    @GetMapping("/{id}")
    public ResponseEntity<VehiculoResponseDTO> obtenerVehiculoPorId(@PathVariable Long id) {
        return ResponseEntity.ok(vehiculoService.buscarPorId(id));
    }

    @GetMapping("/patente/{patente}")
    public ResponseEntity<VehiculoResponseDTO> obtenerVehiculoPorPatente(@PathVariable String patente) {
        return ResponseEntity.ok(vehiculoService.buscarPorPatente(patente));
    }

    @PutMapping("/{id}")
    public ResponseEntity<VehiculoResponseDTO> actualizarVehiculo(
            @PathVariable Long id,
            @Valid @RequestBody VehiculoRequestDTO request) {
        return ResponseEntity.ok(vehiculoService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarVehiculo(@PathVariable Long id) {
        vehiculoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
