package com.ecomerce.utilidades;

import com.ecomerce.configuracion.errores.personalizados.SolicitudInvalidaException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public final class PaginacionUtil {

    public static final int TAMANIO_MAXIMO = 100;

    private PaginacionUtil() {}

    /** La primera página es la 0. Los registros más nuevos van primero. */
    public static Pageable crear(int pagina, int tamanio) {
        if (pagina < 0) {
            throw new SolicitudInvalidaException("La página no puede ser negativa");
        }
        if (tamanio < 1 || tamanio > TAMANIO_MAXIMO) {
            throw new SolicitudInvalidaException(
                    "El tamaño de página debe estar entre 1 y " + TAMANIO_MAXIMO);
        }
        return PageRequest.of(pagina, tamanio, Sort.by(Sort.Direction.DESC, "id"));
    }
}
