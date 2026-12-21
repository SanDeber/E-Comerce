package com.ecomerce.configuracion.seguridad;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.nio.charset.StandardCharsets;
import java.util.List;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.servlet.HandlerExceptionResolver;

@Configuration
@EnableMethodSecurity
public class SeguridadConfig {

    /** Rutas que no piden token. Todo lo que no esté acá exige iniciar sesión. */
    private static final String[] RUTAS_PUBLICAS = {"/api/auth/**", "/imagenes/**"};

    /** Dato del token que lleva el rol del usuario. */
    public static final String CLAIM_ROL = "rol";

    /** Los errores de seguridad pasan por ManejadorGlobalErrores, así salen con el mismo formato. */
    @Bean
    SecurityFilterChain filtroSeguridad(
            HttpSecurity http,
            @Qualifier("handlerExceptionResolver") HandlerExceptionResolver errores) {
        AuthenticationEntryPoint sinSesion =
                (request, response, ex) -> errores.resolveException(request, response, null, ex);
        AccessDeniedHandler sinPermiso =
                (request, response, ex) -> errores.resolveException(request, response, null, ex);

        return http
                // La API usa tokens en el encabezado y no cookies, por eso no necesita CSRF.
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(
                        rutas ->
                                rutas.requestMatchers(RUTAS_PUBLICAS)
                                        .permitAll()
                                        .anyRequest()
                                        .authenticated())
                .oauth2ResourceServer(
                        tokens ->
                                tokens.jwt(Customizer.withDefaults())
                                        .authenticationEntryPoint(sinSesion)
                                        .accessDeniedHandler(sinPermiso))
                .exceptionHandling(
                        e -> e.authenticationEntryPoint(sinSesion).accessDeniedHandler(sinPermiso))
                .build();
    }

    /** Verifica la firma y el vencimiento de cada token. */
    @Bean
    JwtDecoder jwtDecoder(SeguridadPropiedades propiedades) {
        return NimbusJwtDecoder.withSecretKey(clave(propiedades))
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
    }

    /** Firma los tokens nuevos con la misma clave. */
    @Bean
    JwtEncoder jwtEncoder(SeguridadPropiedades propiedades) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(clave(propiedades)));
    }

    private static SecretKey clave(SeguridadPropiedades propiedades) {
        byte[] secreto = propiedades.jwtSecreto().getBytes(StandardCharsets.UTF_8);
        return new SecretKeySpec(secreto, "HmacSHA256");
    }

    /** Convierte el rol del token en un permiso, para usar hasRole('ADMIN'). */
    @Bean
    JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter permisos = new JwtGrantedAuthoritiesConverter();
        permisos.setAuthoritiesClaimName(CLAIM_ROL);
        permisos.setAuthorityPrefix("ROLE_");
        JwtAuthenticationConverter conversor = new JwtAuthenticationConverter();
        conversor.setJwtGrantedAuthoritiesConverter(permisos);
        return conversor;
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource(SeguridadPropiedades propiedades) {
        CorsConfiguration cors = new CorsConfiguration();
        cors.setAllowedOrigins(propiedades.origenesPermitidos());
        cors.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE"));
        cors.setAllowedHeaders(List.of("Authorization", "Content-Type"));

        UrlBasedCorsConfigurationSource fuente = new UrlBasedCorsConfigurationSource();
        fuente.registerCorsConfiguration("/api/**", cors);
        return fuente;
    }
}
