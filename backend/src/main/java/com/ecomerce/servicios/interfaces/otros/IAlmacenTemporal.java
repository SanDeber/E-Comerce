package com.ecomerce.servicios.interfaces.otros;

import java.time.Duration;
import java.util.Optional;

/** Datos que vencen solos: refresh tokens, intentos de login y confirmaciones. */
public interface IAlmacenTemporal {

    void guardar(String clave, String valor, Duration duracion);

    /** Devuelve el valor y lo borra en el mismo paso, así solo se puede usar una vez. */
    Optional<String> consumir(String clave);

    /** Suma uno y devuelve el total. La duración se aplica al empezar a contar. */
    long incrementar(String clave, Duration duracion);

    /** Vuelve a empezar el tiempo de una clave que ya existe. */
    void renovar(String clave, Duration duracion);

    void borrar(String clave);
}
