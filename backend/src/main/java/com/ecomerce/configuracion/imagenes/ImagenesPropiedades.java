package com.ecomerce.configuracion.imagenes;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.nio.file.Path;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/** Valores de "app.imagenes" en application.yml. */
@Validated
@ConfigurationProperties("app.imagenes")
public record ImagenesPropiedades(@NotNull Path carpeta, @NotBlank String urlPublica) {}
