package com.ecomerce.configuracion.errores.personalizados;

import org.springframework.http.HttpStatus;

/** 404: lo que se busca no existe o fue eliminado. */
public class RecursoNoEncontradoException extends ApiException {

    public RecursoNoEncontradoException(String recurso, Long id) {
        super(HttpStatus.NOT_FOUND, "No se encontró: " + recurso + " con id " + id);
    }
}
