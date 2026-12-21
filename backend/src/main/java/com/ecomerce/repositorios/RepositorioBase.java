package com.ecomerce.repositorios;

import com.ecomerce.modelos.EntidadBase;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

/** Consultas comunes que ignoran los registros eliminados. Cada repositorio la extiende. */
@NoRepositoryBean
public interface RepositorioBase<E extends EntidadBase> extends JpaRepository<E, Long> {

    Optional<E> findByIdAndEliminadoFalse(Long id);

    Page<E> findAllByEliminadoFalse(Pageable paginacion);
}
