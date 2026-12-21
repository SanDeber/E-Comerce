package com.ecomerce.configuracion.errores.personalizados;

import org.springframework.http.HttpStatus;

/** 429: se repitió una acción demasiadas veces y quedó bloqueada por un rato. */
public class DemasiadosIntentosException extends ApiException {

    public DemasiadosIntentosException(String mensaje) {
        super(HttpStatus.TOO_MANY_REQUESTS, mensaje);
    }
}
