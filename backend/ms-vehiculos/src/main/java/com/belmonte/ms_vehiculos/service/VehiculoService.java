package com.belmonte.ms_vehiculos.service;

import com.belmonte.ms_vehiculos.dto.VehiculoRequestDTO;
import com.belmonte.ms_vehiculos.dto.VehiculoResponseDTO;

import java.util.List;

public interface VehiculoService {
    VehiculoResponseDTO crear(VehiculoRequestDTO request);
    VehiculoResponseDTO actualizar(Long id, VehiculoRequestDTO request);
    void eliminar(Long id);
    VehiculoResponseDTO buscarPorId(Long id);
    VehiculoResponseDTO buscarPorPatente(String patente);
    List<VehiculoResponseDTO> listar(Integer idTipoVehiculo);
}
