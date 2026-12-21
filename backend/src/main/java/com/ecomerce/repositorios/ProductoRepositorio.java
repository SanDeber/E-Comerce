package com.ecomerce.repositorios;

import com.ecomerce.modelos.Producto;

public interface ProductoRepositorio extends RepositorioBase<Producto> {

    boolean existsByCategoriaIdAndEliminadoFalse(Long categoriaId);
}
