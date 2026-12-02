package com.belmonte.ms_usuarios.service;

import com.belmonte.ms_usuarios.dto.CambioContrasenaDTO;
import com.belmonte.ms_usuarios.dto.LoginRequestDTO;
import com.belmonte.ms_usuarios.dto.UsuarioRequestDTO;
import com.belmonte.ms_usuarios.dto.UsuarioResponseDTO;

import java.util.List;

public interface UsuarioService {
    UsuarioResponseDTO crear(UsuarioRequestDTO request);
    UsuarioResponseDTO actualizar(Long id, UsuarioRequestDTO request);
    void eliminar(Long id);
    UsuarioResponseDTO buscarPorId(Long id);
    List<UsuarioResponseDTO> listar(Integer idRol, Long idEmpresa);
    UsuarioResponseDTO login(LoginRequestDTO request);
    UsuarioResponseDTO cambiarContrasena(Long id, CambioContrasenaDTO request);
    UsuarioResponseDTO cambiarActivo(Long id, boolean activo);
}
