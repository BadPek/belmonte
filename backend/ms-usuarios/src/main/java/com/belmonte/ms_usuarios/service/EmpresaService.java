package com.belmonte.ms_usuarios.service;

import com.belmonte.ms_usuarios.dto.EmpresaResponseDTO;

import java.util.List;

public interface EmpresaService {
    List<EmpresaResponseDTO> listarTodas();
    EmpresaResponseDTO buscarPorId(Long id);
}
