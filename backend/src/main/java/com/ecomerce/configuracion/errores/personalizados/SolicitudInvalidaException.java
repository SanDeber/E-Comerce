package com.ecomerce.configuracion.errores.personalizados;

import org.springframework.http.HttpStatus;

/** 400: los datos enviados no son válidos. */
public class SolicitudInvalidaException extends ApiException {

    public SolicitudInvalidaException(String mensaje) {
        super(HttpStatus.BAD_REQUEST, mensaje);
    }
}
