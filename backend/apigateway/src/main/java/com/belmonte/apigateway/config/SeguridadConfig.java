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
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverterAdapter;
import org.springframework.security.web.server.SecurityWebFilterChain;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

// Spring Security en el API Gateway (CU-01): autenticación con JWT + autorización por rol.
// Toda petición a /api/** debe traer "Authorization: Bearer <token>" con un JWT válido
// (firmado por ms-usuarios con la misma clave y no vencido). Si no, responde 401
// y la petición nunca llega al microservicio.
@Configuration
@EnableWebFluxSecurity
public class SeguridadConfig {

    // Roles: son los mismos nombres de la tabla roles (vienen en el claim "rol" del JWT)
    private static final String ADMIN = "ROLE_ADMIN";
    private static final String ADMIN_EMPRESA = "ROLE_ADMIN_EMPRESA";
    private static final String SOLICITANTE = "ROLE_SOLICITANTE";
    private static final String CONDUCTOR = "ROLE_CONDUCTOR";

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

                        // ---------- Autorización por ROL (claim "rol" del token) ----------
                        // Usuarios: solo el admin de Belmonte crea, edita, desactiva o borra
                        .pathMatchers(HttpMethod.POST, "/api/v1/usuarios").hasAuthority(ADMIN)
                        .pathMatchers(HttpMethod.PUT, "/api/v1/usuarios/*", "/api/v1/usuarios/*/activo").hasAuthority(ADMIN)
                        .pathMatchers(HttpMethod.DELETE, "/api/v1/usuarios/**").hasAuthority(ADMIN)
                        // Viajes: solicitar (CU-02)
                        .pathMatchers(HttpMethod.POST, "/api/v1/viajes").hasAnyAuthority(SOLICITANTE, ADMIN_EMPRESA, ADMIN)
                        // Asignar / reasignar / devolver a pendiente: solo el admin (CU-03, CU-10, RN-05)
                        .pathMatchers(HttpMethod.PUT, "/api/v1/viajes/*/asignar", "/api/v1/viajes/*/reasignar",
                                "/api/v1/viajes/*/liberar").hasAuthority(ADMIN)
                        // Reportar incidencia: solo el conductor (CU-08)
                        .pathMatchers(HttpMethod.POST, "/api/v1/viajes/*/incidencias").hasAuthority(CONDUCTOR)
                        // Vehículos y cobros: los modifica solo el admin de Belmonte
                        .pathMatchers(HttpMethod.POST, "/api/v1/vehiculos/**", "/api/v1/cobros/**").hasAuthority(ADMIN)
                        .pathMatchers(HttpMethod.PUT, "/api/v1/vehiculos/**", "/api/v1/cobros/**").hasAuthority(ADMIN)
                        .pathMatchers(HttpMethod.DELETE, "/api/v1/vehiculos/**").hasAuthority(ADMIN)
                        // Repartir cupos a los trabajadores: admin de la empresa cliente (o admin Belmonte)
                        .pathMatchers(HttpMethod.POST, "/api/v1/cupos/asignaciones").hasAnyAuthority(ADMIN_EMPRESA, ADMIN)

                        // Todo lo demás: basta con un token válido (cualquier rol)
                        .anyExchange().authenticated())
                // Sin token o token inválido -> 401.  Token válido pero rol sin permiso -> 403.
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt
                        .jwtDecoder(jwtDecoder)
                        .jwtAuthenticationConverter(rolesDesdeElToken())))
                .build();
    }

    // Lee el claim "rol" del token (ej. "ROLE_ADMIN") y lo convierte en el permiso de Spring Security
    private ReactiveJwtAuthenticationConverterAdapter rolesDesdeElToken() {
        JwtGrantedAuthoritiesConverter roles = new JwtGrantedAuthoritiesConverter();
        roles.setAuthoritiesClaimName("rol");
        roles.setAuthorityPrefix("");          // el rol ya viene con "ROLE_"
        JwtAuthenticationConverter conversor = new JwtAuthenticationConverter();
        conversor.setJwtGrantedAuthoritiesConverter(roles);
        return new ReactiveJwtAuthenticationConverterAdapter(conversor);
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
