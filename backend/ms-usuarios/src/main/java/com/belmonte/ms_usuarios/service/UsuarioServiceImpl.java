package com.belmonte.ms_usuarios.service;

import com.belmonte.ms_usuarios.dto.CambioContrasenaDTO;
import com.belmonte.ms_usuarios.dto.LoginRequestDTO;
import com.belmonte.ms_usuarios.dto.UsuarioRequestDTO;
import com.belmonte.ms_usuarios.dto.UsuarioResponseDTO;
import com.belmonte.ms_usuarios.exception.CredencialesInvalidasException;
import com.belmonte.ms_usuarios.exception.RecursoNoEncontradoException;
import com.belmonte.ms_usuarios.exception.ReglaNegocioException;
import com.belmonte.ms_usuarios.model.Conductor;
import com.belmonte.ms_usuarios.model.Usuario;
import com.belmonte.ms_usuarios.repository.ConductorRepository;
import com.belmonte.ms_usuarios.repository.RolRepository;
import com.belmonte.ms_usuarios.repository.UsuarioRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import java.util.List;

@Service
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final ConductorRepository conductorRepository;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public UsuarioServiceImpl(UsuarioRepository usuarioRepository, RolRepository rolRepository,
                              ConductorRepository conductorRepository) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.conductorRepository = conductorRepository;
    }

    @Override
    @Transactional
    public UsuarioResponseDTO crear(UsuarioRequestDTO request) {
        if (usuarioRepository.existsByEmail(request.getEmail())) {
            throw new ReglaNegocioException("El email " + request.getEmail() + " ya está registrado");
        }
        if (usuarioRepository.existsByRut(request.getRut())) {
            throw new ReglaNegocioException("El RUT " + request.getRut() + " ya está registrado");
        }
        if (request.getContrasena() == null || request.getContrasena().isBlank()) {
            throw new ReglaNegocioException("La contraseña es obligatoria");
        }
        if (request.getContrasena().length() < 8) {
            throw new ReglaNegocioException("La contraseña debe tener al menos 8 caracteres");
        }
        validarEmpresaSegunRol(request);
        boolean esConductor = request.getIdRol() == 4;
        if (esConductor && (request.getClaseLicencia() == null || request.getClaseLicencia().isBlank())) {
            throw new ReglaNegocioException("Para un conductor la clase de licencia es obligatoria");
        }

        Usuario usuario = new Usuario();
        copiarDatos(usuario, request);
        usuario.setPasswordHash(encoder.encode(request.getContrasena()));   // nunca se guarda la clave en texto
        Usuario guardado = usuarioRepository.save(usuario);

        // Un conductor también va en la tabla conductores (mismo id), si no, no se le pueden asignar viajes
        if (esConductor) {
            LocalDate vencimiento = request.getVencimientoLicencia() != null
                    ? request.getVencimientoLicencia() : LocalDate.now().plusYears(2);
            conductorRepository.save(new Conductor(guardado.getIdUsuario(),
                    request.getClaseLicencia().trim().toUpperCase(), vencimiento, null, true));
        }
        return toResponseDTO(guardado);
    }

    // Cambiar contraseña: primero se comprueba la actual con BCrypt
    @Override
    public UsuarioResponseDTO cambiarContrasena(Long id, CambioContrasenaDTO request) {
        Usuario usuario = obtener(id);
        if (!encoder.matches(request.getActual(), usuario.getPasswordHash())) {
            throw new ReglaNegocioException("La contraseña actual no es correcta");
        }
        if (request.getActual().equals(request.getNueva())) {
            throw new ReglaNegocioException("La contraseña nueva debe ser distinta a la actual");
        }
        usuario.setPasswordHash(encoder.encode(request.getNueva()));
        return toResponseDTO(usuarioRepository.save(usuario));
    }

    @Override
    public UsuarioResponseDTO actualizar(Long id, UsuarioRequestDTO request) {
        Usuario usuario = obtener(id);
        validarEmpresaSegunRol(request);
        copiarDatos(usuario, request);
        if (request.getContrasena() != null && !request.getContrasena().isBlank()) {
            usuario.setPasswordHash(encoder.encode(request.getContrasena()));
        }
        return toResponseDTO(usuarioRepository.save(usuario));
    }

    // "Borrado lógico": no se elimina la fila (tiene viajes, historial y cobros asociados),
    // solo se marca activo = false. El login ya rechaza a los usuarios inactivos.
    @Override
    public UsuarioResponseDTO cambiarActivo(Long id, boolean activo) {
        Usuario usuario = obtener(id);
        usuario.setActivo(activo);
        return toResponseDTO(usuarioRepository.save(usuario));
    }

    @Override
    public void eliminar(Long id) {
        if (!usuarioRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("Usuario con ID " + id + " no encontrado");
        }
        usuarioRepository.deleteById(id);
    }

    @Override
    public UsuarioResponseDTO buscarPorId(Long id) {
        return toResponseDTO(obtener(id));
    }

    // Lista todos, o filtra por rol o por empresa (?idRol=4  ó  ?idEmpresa=1)
    @Override
    public List<UsuarioResponseDTO> listar(Integer idRol, Long idEmpresa) {
        List<Usuario> usuarios;
        if (idRol != null) {
            usuarios = usuarioRepository.findByIdRol(idRol);
        } else if (idEmpresa != null) {
            usuarios = usuarioRepository.findByIdEmpresa(idEmpresa);
        } else {
            usuarios = usuarioRepository.findAll();
        }
        return usuarios.stream().map(this::toResponseDTO).toList();
    }

    // Login: busca por email y compara la contraseña con el hash BCrypt guardado
    @Override
    public UsuarioResponseDTO login(LoginRequestDTO request) {
        Usuario usuario = usuarioRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new CredencialesInvalidasException("Correo o contraseña incorrectos"));
        if (!Boolean.TRUE.equals(usuario.getActivo())
                || !encoder.matches(request.getContrasena(), usuario.getPasswordHash())) {
            throw new CredencialesInvalidasException("Correo o contraseña incorrectos");
        }
        return toResponseDTO(usuario);
    }

    // Regla de negocio: solicitante y admin de empresa deben tener empresa; admin y conductor no
    private void validarEmpresaSegunRol(UsuarioRequestDTO request) {
        boolean necesitaEmpresa = request.getIdRol() == 2 || request.getIdRol() == 3;
        if (necesitaEmpresa && request.getIdEmpresa() == null) {
            throw new ReglaNegocioException("Este rol debe pertenecer a una empresa");
        }
        if (!necesitaEmpresa && request.getIdEmpresa() != null) {
            throw new ReglaNegocioException("El admin de Belmonte y los conductores no pertenecen a una empresa cliente");
        }
    }

    private void copiarDatos(Usuario usuario, UsuarioRequestDTO request) {
        usuario.setIdRol(request.getIdRol());
        usuario.setIdEmpresa(request.getIdEmpresa());
        usuario.setRut(request.getRut());
        usuario.setNombres(request.getNombres());
        usuario.setApellidos(request.getApellidos());
        usuario.setEmail(request.getEmail());
        usuario.setTelefono(request.getTelefono());
        usuario.setActivo(request.getActivo() != null ? request.getActivo() : true);
    }

    private Usuario obtener(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario con ID " + id + " no encontrado"));
    }

    private UsuarioResponseDTO toResponseDTO(Usuario usuario) {
        String nombreRol = rolRepository.findById(usuario.getIdRol())
                .map(r -> r.getNombre())
                .orElse("DESCONOCIDO");
        return new UsuarioResponseDTO(
                usuario.getIdUsuario(),
                usuario.getIdRol(),
                nombreRol,
                usuario.getIdEmpresa(),
                usuario.getRut(),
                usuario.getNombres(),
                usuario.getApellidos(),
                usuario.getEmail(),
                usuario.getTelefono(),
                usuario.getActivo()
        );
    }
}
