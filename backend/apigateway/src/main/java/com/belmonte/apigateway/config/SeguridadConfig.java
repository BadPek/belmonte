package com.belmonte.apigateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.web.server.SecurityWebFilterChain;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

// Spring Security en el API Gateway (CU-01).
// Toda petición a /api/** debe traer "Authorization: Bearer <token>" con un JWT válido
// (firmado por ms-usuarios con la misma clave y no vencido). Si no, responde 401
// y la petición nunca llega al microservicio.
@Configuration
@EnableWebFluxSecurity
public class SeguridadConfig {

    @Bean
    public SecurityWebFilterChain filtrosDeSeguridad(ServerHttpSecurity http, ReactiveJwtDecoder jwtDecoder) {
        return http
                // API REST sin sesión ni formularios: no se usa CSRF, ni login básico, ni formulario
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .httpBasic(ServerHttpSecurity.HttpBasicSpec::disable)
                .formLogin(ServerHttpSecurity.FormLoginSpec::disable)
                .authorizeExchange(rutas -> rutas
                        // Públicas: el login (ahí se obtiene el token) y la documentación Swagger
                        .pathMatchers(HttpMethod.POST, "/api/v1/usuarios/login").permitAll()
                        .pathMatchers("/swagger-ui.html", "/swagger-ui/**", "/webjars/**",
                                "/v3/api-docs/**", "/docs/**").permitAll()
                        .pathMatchers(HttpMethod.OPTIONS).permitAll()
                        // Todo lo demás exige token
                        .anyExchange().authenticated())
                // Valida el JWT del header Authorization
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt.jwtDecoder(jwtDecoder)))
                .build();
    }

    // Verifica la firma HMAC-SHA256 y la fecha de vencimiento del token
    @Bean
    public ReactiveJwtDecoder jwtDecoder(@Value("${jwt.secreto}") String secreto) {
        SecretKey clave = new SecretKeySpec(secreto.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        return NimbusReactiveJwtDecoder.withSecretKey(clave)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
    }
}
