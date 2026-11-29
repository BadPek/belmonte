package com.belmonte.ms_cobros.service;

import com.belmonte.ms_cobros.dto.CobroCupoDTO;
import com.belmonte.ms_cobros.dto.CobroRequestDTO;
import com.belmonte.ms_cobros.dto.CobroResponseDTO;

import java.util.List;

public interface CobroService {
    CobroResponseDTO crear(CobroRequestDTO request);
    List<CobroResponseDTO> listar(Long idEmpresa, String periodo);
    CobroResponseDTO buscarPorId(Long id);
    CobroResponseDTO pagar(Long id);
    List<CobroCupoDTO> listarCupos(Long idCobro);
    CobroCupoDTO agregarCupo(Long idCobro, CobroCupoDTO request);
}
