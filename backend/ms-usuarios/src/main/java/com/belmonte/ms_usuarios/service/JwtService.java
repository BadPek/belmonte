package com.belmonte.ms_usuarios.service;

import com.belmonte.ms_usuarios.dto.UsuarioResponseDTO;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

// Genera el token JWT del login (firmado con HMAC-SHA256 y una clave secreta).
// El API Gateway tiene la MISMA clave y valida la firma en cada petición (Spring Security).
@Service
public class JwtService {

    private final JwtEncoder encoder;
    private final long horas;

    public JwtService(@Value("${jwt.secreto}") String secreto,
                      @Value("${jwt.horas:8}") long horas) {
        SecretKey clave = new SecretKeySpec(secreto.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        this.encoder = new NimbusJwtEncoder(new ImmutableSecret<>(clave));
        this.horas = horas;
    }

    // Token con: sub = idUsuario, email, rol y vencimiento (una jornada de trabajo)
    public String generar(UsuarioResponseDTO usuario) {
        Instant ahora = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("belmonte-ms-usuarios")
                .subject(String.valueOf(usuario.getIdUsuario()))
                .issuedAt(ahora)
                .expiresAt(ahora.plus(horas, ChronoUnit.HOURS))
                .claim("email", usuario.getEmail())
                .claim("rol", usuario.getRol())
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    public long getHoras() {
        return horas;
    }
}
