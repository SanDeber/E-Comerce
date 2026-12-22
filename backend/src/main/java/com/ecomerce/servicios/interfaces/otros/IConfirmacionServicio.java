package com.ecomerce.servicios.interfaces.otros;

import com.ecomerce.dtos.response.ConfirmacionResponse;

/** Doble confirmación para acciones delicadas: primero se pide un código y después se usa. */
public interface IConfirmacionServicio {

    /** @param accion texto que identifica qué se confirma, por ejemplo "eliminar-producto:7" */
    ConfirmacionResponse pedir(String accion);

    /** Lanza SolicitudInvalidaException si el código venció, ya se usó o es de otra acción. */
    void validar(String accion, String codigo);
}
