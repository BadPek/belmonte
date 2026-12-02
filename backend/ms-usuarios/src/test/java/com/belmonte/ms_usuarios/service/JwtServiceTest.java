package com.belmonte.ms_usuarios.service;

import com.belmonte.ms_usuarios.dto.UsuarioResponseDTO;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

// CU-01: el token generado al hacer login se puede validar con la misma clave (como hace el gateway)
class JwtServiceTest {

    private static final String SECRETO = "clave-de-prueba-para-los-tests-de-jwt-belmonte-2026";

    private final JwtService jwtService = new JwtService(SECRETO, 8);

    private UsuarioResponseDTO pedro() {
        return new UsuarioResponseDTO(7L, 4, "ROLE_CONDUCTOR", null, "11111111-1",
                "Pedro", "Soto", "pedro.soto@belmonte.test", "+56900000007", true);
    }

    private NimbusJwtDecoder decoder(String secreto) {
        return NimbusJwtDecoder
                .withSecretKey(new SecretKeySpec(secreto.getBytes(StandardCharsets.UTF_8), "HmacSHA256"))
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
    }

    @Test
    void generar_tokenValidoConLosDatosDelUsuario() {
        String token = jwtService.generar(pedro());

        Jwt jwt = decoder(SECRETO).decode(token);

        assertEquals("7", jwt.getSubject());
        assertEquals("ROLE_CONDUCTOR", jwt.getClaimAsString("rol"));
        assertEquals("pedro.soto@belmonte.test", jwt.getClaimAsString("email"));
    }

    @Test
    void generar_tokenNoSirveConOtraClave() {
        String token = jwtService.generar(pedro());

        assertThrows(JwtException.class, () ->
                decoder("otra-clave-distinta-que-no-es-la-del-sistema-belmonte").decode(token));
    }
}
