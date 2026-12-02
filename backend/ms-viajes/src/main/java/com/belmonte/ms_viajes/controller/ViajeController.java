package com.belmonte.ms_viajes.controller;

import com.belmonte.ms_viajes.dto.*;
import com.belmonte.ms_viajes.service.ViajeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/viajes")
public class ViajeController {

    private final ViajeService viajeService;

    public ViajeController(ViajeService viajeService) {
        this.viajeService = viajeService;
    }

    // El solicitante pide un viaje (queda PENDIENTE)
    @PostMapping
    public ResponseEntity<ViajeResponseDTO> crearViaje(@Valid @RequestBody ViajeRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(viajeService.crear(request));
    }

    // GET /api/v1/viajes · ?idSolicitante=3 · ?idConductor=6 · ?idEmpresa=1 · ?idEstado=1
    @GetMapping
    public ResponseEntity<List<ViajeResponseDTO>> listarViajes(
            @RequestParam(required = false) Long idSolicitante,
            @RequestParam(required = false) Long idConductor,
            @RequestParam(required = false) Long idEmpresa,
            @RequestParam(required = false) Integer idEstado) {
        return ResponseEntity.ok(viajeService.listar(idSolicitante, idConductor, idEmpresa, idEstado));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ViajeResponseDTO> obtenerViajePorId(@PathVariable Long id) {
        return ResponseEntity.ok(viajeService.buscarPorId(id));
    }

    // CU-03: el admin de Belmonte asigna conductor y vehículo a un viaje PENDIENTE
    @PutMapping("/{id}/asignar")
    public ResponseEntity<ViajeResponseDTO> asignarViaje(
            @PathVariable Long id,
            @Valid @RequestBody AsignarRequestDTO request) {
        return ResponseEntity.ok(viajeService.asignar(id, request));
    }

    // CU-10: el admin cambia el conductor de un viaje ASIGNADO (motivo obligatorio)
    @PutMapping("/{id}/reasignar")
    public ResponseEntity<ViajeResponseDTO> reasignarViaje(
            @PathVariable Long id,
            @Valid @RequestBody ReasignarRequestDTO request) {
        return ResponseEntity.ok(viajeService.reasignar(id, request));
    }

    // CU-10 A1: sin choferes de reemplazo, el admin devuelve el viaje a PENDIENTE (motivo obligatorio)
    @PutMapping("/{id}/liberar")
    public ResponseEntity<ViajeResponseDTO> liberarViaje(
            @PathVariable Long id,
            @Valid @RequestBody LiberarRequestDTO request) {
        return ResponseEntity.ok(viajeService.liberar(id, request));
    }

    @GetMapping("/{id}/reasignaciones")
    public ResponseEntity<List<ReasignacionResponseDTO>> reasignaciones(@PathVariable Long id) {
        return ResponseEntity.ok(viajeService.reasignaciones(id));
    }

    // CU-05 iniciar (3), CU-07 finalizar (4) o cancelar (5)
    @PutMapping("/{id}/estado")
    public ResponseEntity<ViajeResponseDTO> cambiarEstado(
            @PathVariable Long id,
            @Valid @RequestBody CambioEstadoRequestDTO request) {
        return ResponseEntity.ok(viajeService.cambiarEstado(id, request));
    }

    // Seguimiento: todos los cambios de estado del viaje
    @GetMapping("/{id}/historial")
    public ResponseEntity<List<HistorialResponseDTO>> historial(@PathVariable Long id) {
        return ResponseEntity.ok(viajeService.historial(id));
    }

    @GetMapping("/{id}/incidencias")
    public ResponseEntity<List<IncidenciaResponseDTO>> listarIncidencias(@PathVariable Long id) {
        return ResponseEntity.ok(viajeService.incidencias(id));
    }

    @PostMapping("/{id}/incidencias")
    public ResponseEntity<IncidenciaResponseDTO> registrarIncidencia(
            @PathVariable Long id,
            @Valid @RequestBody IncidenciaRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(viajeService.registrarIncidencia(id, request));
    }
}
