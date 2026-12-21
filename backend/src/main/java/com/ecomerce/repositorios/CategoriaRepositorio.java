package com.ecomerce.repositorios;

import com.ecomerce.modelos.Categoria;
import java.util.Optional;

public interface CategoriaRepositorio extends RepositorioBase<Categoria> {

    Optional<Categoria> findFirstByNombreIgnoreCaseAndEliminadoFalse(String nombre);
}
