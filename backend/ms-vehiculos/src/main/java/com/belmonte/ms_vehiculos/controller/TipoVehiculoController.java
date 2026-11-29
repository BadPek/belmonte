package com.belmonte.ms_vehiculos.controller;

import com.belmonte.ms_vehiculos.dto.TipoVehiculoResponseDTO;
import com.belmonte.ms_vehiculos.service.TipoVehiculoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/tipos-vehiculo")
public class TipoVehiculoController {

    private final TipoVehiculoService tipoVehiculoService;

    public TipoVehiculoController(TipoVehiculoService tipoVehiculoService) {
        this.tipoVehiculoService = tipoVehiculoService;
    }

    @GetMapping
    public ResponseEntity<List<TipoVehiculoResponseDTO>> listarTipos() {
        return ResponseEntity.ok(tipoVehiculoService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TipoVehiculoResponseDTO> obtenerTipoPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(tipoVehiculoService.buscarPorId(id));
    }
}
