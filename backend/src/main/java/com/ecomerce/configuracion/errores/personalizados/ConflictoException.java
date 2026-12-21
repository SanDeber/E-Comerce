package com.ecomerce.configuracion.errores.personalizados;

import org.springframework.http.HttpStatus;

/** 409: choca con el estado actual, por ejemplo un mail ya registrado o falta de stock. */
public class ConflictoException extends ApiException {

    public ConflictoException(String mensaje) {
        super(HttpStatus.CONFLICT, mensaje);
    }
}
