package com.ecomerce.configuracion.errores.personalizados;

import org.springframework.http.HttpStatus;

/** 401: falta iniciar sesión o las credenciales no son correctas. */
public class NoAutenticadoException extends ApiException {

    public NoAutenticadoException(String mensaje) {
        super(HttpStatus.UNAUTHORIZED, mensaje);
    }
}
