package com.belmonte.ms_usuarios.controller;

import com.belmonte.ms_usuarios.dto.CambioContrasenaDTO;
import com.belmonte.ms_usuarios.dto.LoginRequestDTO;
import com.belmonte.ms_usuarios.dto.LoginResponseDTO;
import com.belmonte.ms_usuarios.dto.UsuarioRequestDTO;
import com.belmonte.ms_usuarios.dto.UsuarioResponseDTO;
import com.belmonte.ms_usuarios.service.JwtService;
import com.belmonte.ms_usuarios.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    private final JwtService jwtService;

    public UsuarioController(UsuarioService usuarioService, JwtService jwtService) {
        this.usuarioService = usuarioService;
        this.jwtService = jwtService;
    }

    // CU-01 Login: valida con BCrypt y devuelve el token JWT + el usuario con su rol, o 401
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
        UsuarioResponseDTO usuario = usuarioService.login(request);
        String token = jwtService.generar(usuario);
        return ResponseEntity.ok(new LoginResponseDTO(token, "Bearer", jwtService.getHoras(), usuario));
    }

    @PostMapping
    public ResponseEntity<UsuarioResponseDTO> crearUsuario(@Valid @RequestBody UsuarioRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.crear(request));
    }

    // GET /api/v1/usuarios  ·  ?idRol=4 (conductores)  ·  ?idEmpresa=1 (trabajadores de una empresa)
    @GetMapping
    public ResponseEntity<List<UsuarioResponseDTO>> listarUsuarios(
            @RequestParam(required = false) Integer idRol,
            @RequestParam(required = false) Long idEmpresa) {
        return ResponseEntity.ok(usuarioService.listar(idRol, idEmpresa));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponseDTO> obtenerUsuarioPorId(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UsuarioResponseDTO> actualizarUsuario(
            @PathVariable Long id,
            @Valid @RequestBody UsuarioRequestDTO request) {
        return ResponseEntity.ok(usuarioService.actualizar(id, request));
    }

    // Cambiar contraseña: { "actual": "...", "nueva": "..." }
    @PutMapping("/{id}/contrasena")
    public ResponseEntity<UsuarioResponseDTO> cambiarContrasena(
            @PathVariable Long id,
            @Valid @RequestBody CambioContrasenaDTO request) {
        return ResponseEntity.ok(usuarioService.cambiarContrasena(id, request));
    }

    // Activar / desactivar usuario (borrado lógico): PUT /api/v1/usuarios/{id}/activo?activo=false
    @PutMapping("/{id}/activo")
    public ResponseEntity<UsuarioResponseDTO> cambiarActivo(
            @PathVariable Long id,
            @RequestParam boolean activo) {
        return ResponseEntity.ok(usuarioService.cambiarActivo(id, activo));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarUsuario(@PathVariable Long id) {
        usuarioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
