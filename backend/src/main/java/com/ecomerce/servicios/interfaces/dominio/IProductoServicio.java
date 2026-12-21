package com.ecomerce.servicios.interfaces.dominio;

import com.ecomerce.dtos.request.ProductoRequest;
import com.ecomerce.dtos.response.ConfirmacionResponse;
import com.ecomerce.dtos.response.ProductoResponse;

public interface IProductoServicio extends IServicioDominio<ProductoRequest, ProductoResponse> {

    /** Primer paso para eliminar: devuelve el código que confirma la eliminación. */
    ConfirmacionResponse pedirEliminacion(Long id);

    /** Segundo paso: elimina si el código es válido. */
    void confirmarEliminacion(Long id, String codigo);
}
