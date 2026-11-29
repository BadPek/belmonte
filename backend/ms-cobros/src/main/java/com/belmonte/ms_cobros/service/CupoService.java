package com.belmonte.ms_cobros.service;

import com.belmonte.ms_cobros.dto.*;

import java.util.List;

public interface CupoService {
    List<CobroCupoDTO> listarLineas();
    List<CupoResumenDTO> resumenEmpresa(Long idEmpresa, String periodo);
    List<CupoUsuarioDTO> cuposUsuario(Long idUsuario, String periodo);
    List<AsignacionResponseDTO> listarAsignaciones(Long idUsuario);
    AsignacionResponseDTO asignar(AsignacionRequestDTO request);
}
