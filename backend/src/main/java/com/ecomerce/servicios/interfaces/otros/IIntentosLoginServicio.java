package com.ecomerce.servicios.interfaces.otros;

public interface IIntentosLoginServicio {

    /** Cuenta un intento. Lanza DemasiadosIntentosException si el mail está bloqueado. */
    void registrarIntento(String email);

    /** Vuelve la cuenta a cero después de un ingreso correcto. */
    void reiniciar(String email);
}
