package com.ecomerce.configuracion.seguridad;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Duration;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

/** Valores de "app.seguridad" en application.yml. */
@Validated
@ConfigurationProperties("app.seguridad")
public record SeguridadPropiedades(
        @NotNull @Size(min = 32, message = "JWT_SECRETO debe tener 32 caracteres o más")
                String jwtSecreto,
        @NotEmpty List<String> origenesPermitidos,
        @DefaultValue("24h") Duration duracionToken,
        @DefaultValue("7d") Duration duracionRefresh,
        @DefaultValue("5") int intentosMaximos,
        @DefaultValue("15m") Duration duracionBloqueo) {}
