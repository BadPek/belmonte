package com.belmonte.ms_vehiculos.service;

import com.belmonte.ms_vehiculos.dto.TipoVehiculoResponseDTO;

import java.util.List;

public interface TipoVehiculoService {
    List<TipoVehiculoResponseDTO> listarTodos();
    TipoVehiculoResponseDTO buscarPorId(Integer id);
}
