package com.ecomerce.configuracion.errores.personalizados;

import org.springframework.http.HttpStatus;

/** Base de los errores propios. El mensaje le llega tal cual al usuario. */
public abstract class ApiException extends RuntimeException {

    private final HttpStatus estado;

    protected ApiException(HttpStatus estado, String mensaje) {
        super(mensaje);
        this.estado = estado;
    }

    public HttpStatus getEstado() {
        return estado;
    }
}
