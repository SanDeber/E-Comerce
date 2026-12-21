package com.ecomerce.configuracion.errores.personalizados;

import org.springframework.http.HttpStatus;

/** 403: el usuario no tiene permiso para esta acción. */
public class AccesoDenegadoException extends ApiException {

    public AccesoDenegadoException(String mensaje) {
        super(HttpStatus.FORBIDDEN, mensaje);
    }
}
