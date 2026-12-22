package com.ecomerce.configuracion.imagenes;

import java.time.Duration;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.CacheControl;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Muestra en /imagenes los archivos de la carpeta local. Si van a la nube, se borra. */
@Configuration
public class ImagenesLocalesConfig implements WebMvcConfigurer {

    private final ImagenesPropiedades propiedades;

    public ImagenesLocalesConfig(ImagenesPropiedades propiedades) {
        this.propiedades = propiedades;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registro) {
        String carpeta = propiedades.carpeta().toAbsolutePath().normalize().toUri().toString();
        registro.addResourceHandler("/imagenes/**")
                .addResourceLocations(carpeta.endsWith("/") ? carpeta : carpeta + "/")
                // Cada imagen tiene un nombre único que nunca cambia de contenido.
                .setCacheControl(CacheControl.maxAge(Duration.ofDays(365)).cachePublic());
    }
}
