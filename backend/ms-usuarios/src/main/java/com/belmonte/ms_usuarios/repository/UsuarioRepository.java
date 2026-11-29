package com.belmonte.ms_usuarios.repository;

import com.belmonte.ms_usuarios.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    boolean existsByEmail(String email);
    boolean existsByRut(String rut);
    Optional<Usuario> findByEmail(String email);
    List<Usuario> findByIdRol(Integer idRol);
    List<Usuario> findByIdEmpresa(Long idEmpresa);
}
