package com.belmonte.ms_usuarios.service;

import com.belmonte.ms_usuarios.dto.LoginRequestDTO;
import com.belmonte.ms_usuarios.dto.UsuarioResponseDTO;
import com.belmonte.ms_usuarios.exception.CredencialesInvalidasException;
import com.belmonte.ms_usuarios.model.Rol;
import com.belmonte.ms_usuarios.model.Usuario;
import com.belmonte.ms_usuarios.repository.ConductorRepository;
import com.belmonte.ms_usuarios.repository.RolRepository;
import com.belmonte.ms_usuarios.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Pruebas unitarias con Mockito: el repository es FALSO (@Mock), así se prueba solo la lógica
// del service, sin MySQL. CU-01 Iniciar sesión.
@ExtendWith(MockitoExtension.class)
class UsuarioServiceImplTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private RolRepository rolRepository;

    @Mock
    private ConductorRepository conductorRepository;

    @InjectMocks
    private UsuarioServiceImpl usuarioService;

    private Usuario daniela(boolean activo) {
        Usuario u = new Usuario();
        u.setIdUsuario(3L);
        u.setIdRol(3);
        u.setIdEmpresa(1L);
        u.setEmail("daniela.munoz@andessur.test");
        u.setPasswordHash(new BCryptPasswordEncoder().encode("Password123*"));
        u.setActivo(activo);
        return u;
    }

    @Test
    void login_conClaveCorrecta_devuelveElUsuarioConSuRol() {
        Rol rol = new Rol();
        rol.setIdRol(3);
        rol.setNombre("ROLE_SOLICITANTE");
        when(usuarioRepository.findByEmail("daniela.munoz@andessur.test")).thenReturn(Optional.of(daniela(true)));
        when(rolRepository.findById(3)).thenReturn(Optional.of(rol));

        UsuarioResponseDTO resultado = usuarioService.login(
                new LoginRequestDTO("daniela.munoz@andessur.test", "Password123*"));

        assertEquals(3L, resultado.getIdUsuario());
        assertEquals("ROLE_SOLICITANTE", resultado.getRol());
    }

    @Test
    void login_conClaveIncorrecta_lanza401() {
        when(usuarioRepository.findByEmail("daniela.munoz@andessur.test")).thenReturn(Optional.of(daniela(true)));

        assertThrows(CredencialesInvalidasException.class, () ->
                usuarioService.login(new LoginRequestDTO("daniela.munoz@andessur.test", "otraClave")));
    }

    @Test
    void login_conCorreoQueNoExiste_lanza401() {
        when(usuarioRepository.findByEmail("nadie@belmonte.test")).thenReturn(Optional.empty());

        assertThrows(CredencialesInvalidasException.class, () ->
                usuarioService.login(new LoginRequestDTO("nadie@belmonte.test", "Password123*")));
    }

    @Test
    void login_conUsuarioInactivo_lanza401() {
        when(usuarioRepository.findByEmail("daniela.munoz@andessur.test")).thenReturn(Optional.of(daniela(false)));

        assertThrows(CredencialesInvalidasException.class, () ->
                usuarioService.login(new LoginRequestDTO("daniela.munoz@andessur.test", "Password123*")));
    }

    // Borrado lógico: desactivar no borra la fila, solo deja activo = false
    @Test
    void cambiarActivo_desactivaSinBorrarElUsuario() {
        Usuario usuario = daniela(true);
        when(usuarioRepository.findById(3L)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.save(usuario)).thenReturn(usuario);

        UsuarioResponseDTO resultado = usuarioService.cambiarActivo(3L, false);

        assertEquals(false, resultado.getActivo());
        verify(usuarioRepository, never()).deleteById(3L);
    }
}
