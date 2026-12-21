package com.ecomerce.servicios.interfaces.dominio;

import com.ecomerce.dtos.response.PaginaResponse;

/**
 * Operaciones get, post, put y delete que comparten las entidades del sistema.
 *
 * @param <Q> request
 * @param <R> response
 */
public interface IServicioDominio<Q, R> {

    R obtener(Long id);

    PaginaResponse<R> listar(int pagina, int tamanio);

    R crear(Q request);

    R modificar(Long id, Q request);

    void eliminar(Long id);
}
