package com.ecomerce.servicios.interfaces.otros;

/**
 * Único lugar que sabe dónde se guardan las imágenes. La base guarda solo la referencia, así
 * que cambiar de lugar (por ejemplo, a la nube) es escribir otra implementación.
 */
public interface IImagenServicio {

    /** Guarda la imagen y devuelve su referencia. Acepta JPG, PNG y WEBP. */
    String guardar(byte[] contenido);

    boolean existe(String referencia);

    /** Dirección pública para mostrar la imagen. */
    String url(String referencia);
}
