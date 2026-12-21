package com.ecomerce.repositorios;

import com.ecomerce.modelos.Usuario;
import java.util.Optional;

public interface UsuarioRepositorio extends RepositorioBase<Usuario> {

    Optional<Usuario> findByEmailAndEliminadoFalse(String email);

    boolean existsByEmail(String email);
}
