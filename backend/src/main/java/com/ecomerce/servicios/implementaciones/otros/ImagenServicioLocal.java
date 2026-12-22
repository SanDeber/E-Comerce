package com.ecomerce.servicios.implementaciones.otros;

import com.ecomerce.configuracion.errores.personalizados.SolicitudInvalidaException;
import com.ecomerce.configuracion.imagenes.ImagenesPropiedades;
import com.ecomerce.servicios.interfaces.otros.IImagenServicio;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;

/** Guarda las imágenes en una carpeta del servidor. */
@Service
public class ImagenServicioLocal implements IImagenServicio {

    /** También impide que una referencia apunte a un archivo fuera de la carpeta. */
    private static final Pattern REFERENCIA = Pattern.compile("[0-9a-f-]{36}\\.(jpg|png|webp)");

    private final ImagenesPropiedades propiedades;

    public ImagenServicioLocal(ImagenesPropiedades propiedades) {
        this.propiedades = propiedades;
    }

    @Override
    public String guardar(byte[] contenido) {
        String referencia = UUID.randomUUID() + "." + extension(contenido);
        try {
            Files.createDirectories(propiedades.carpeta());
            Files.write(ruta(referencia), contenido);
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
        return referencia;
    }

    @Override
    public boolean existe(String referencia) {
        return REFERENCIA.matcher(referencia).matches() && Files.isRegularFile(ruta(referencia));
    }

    @Override
    public String url(String referencia) {
        return propiedades.urlPublica() + "/" + referencia;
    }

    private Path ruta(String referencia) {
        return propiedades.carpeta().resolve(referencia);
    }

    /** Mira los primeros bytes, porque el nombre y el tipo que manda el navegador se falsean. */
    private static String extension(byte[] c) {
        String inicio = new String(c, 0, Math.min(c.length, 12), StandardCharsets.ISO_8859_1);
        if (inicio.startsWith("\u00FF\u00D8\u00FF")) {
            return "jpg";
        }
        if (inicio.startsWith("\u0089PNG\r\n\u001A\n")) {
            return "png";
        }
        if (inicio.startsWith("RIFF") && inicio.startsWith("WEBP", 8)) {
            return "webp";
        }
        throw new SolicitudInvalidaException("La imagen tiene que ser JPG, PNG o WEBP");
    }
}
