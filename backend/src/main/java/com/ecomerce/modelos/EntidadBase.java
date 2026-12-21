package com.ecomerce.modelos;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import java.time.Instant;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

/** Campos que comparten todas las tablas. Cada modelo la extiende. */
@MappedSuperclass
public abstract class EntidadBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant fechaCreacion;

    @UpdateTimestamp
    @Column(nullable = false)
    private Instant fechaModificacion;

    /** Borrado lógico: el registro queda en la base pero deja de mostrarse. */
    @Column(nullable = false)
    private boolean eliminado = false;

    public Long getId() {
        return id;
    }

    public Instant getFechaCreacion() {
        return fechaCreacion;
    }

    public Instant getFechaModificacion() {
        return fechaModificacion;
    }

    public boolean isEliminado() {
        return eliminado;
    }

    public void marcarEliminado() {
        this.eliminado = true;
    }
}
