package com.belmonte.ms_usuarios.service;

import com.belmonte.ms_usuarios.dto.EmpresaResponseDTO;
import com.belmonte.ms_usuarios.exception.RecursoNoEncontradoException;
import com.belmonte.ms_usuarios.model.Empresa;
import com.belmonte.ms_usuarios.repository.EmpresaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmpresaServiceImpl implements EmpresaService {

    private final EmpresaRepository empresaRepository;

    public EmpresaServiceImpl(EmpresaRepository empresaRepository) {
        this.empresaRepository = empresaRepository;
    }

    @Override
    public List<EmpresaResponseDTO> listarTodas() {
        return empresaRepository.findAll().stream().map(this::toResponseDTO).toList();
    }

    @Override
    public EmpresaResponseDTO buscarPorId(Long id) {
        Empresa empresa = empresaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empresa con ID " + id + " no encontrada"));
        return toResponseDTO(empresa);
    }

    private EmpresaResponseDTO toResponseDTO(Empresa e) {
        return new EmpresaResponseDTO(e.getIdEmpresa(), e.getRutEmpresa(), e.getRazonSocial(), e.getGiro(),
                e.getDireccion(), e.getTelefono(), e.getEmailContacto(), e.getActiva());
    }
}
