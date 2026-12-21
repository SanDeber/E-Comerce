package com.ecomerce.mappers;

/**
 * Conversiones que tiene que saber hacer cada mapper.
 *
 * @param <Q> request
 * @param <E> entidad
 * @param <R> response
 */
public interface MapperBase<Q, E, R> {

    E aEntidad(Q request);

    /** Copia los datos del request sobre una entidad que ya existe. */
    void actualizarEntidad(Q request, E entidad);

    R aResponse(E entidad);
}
