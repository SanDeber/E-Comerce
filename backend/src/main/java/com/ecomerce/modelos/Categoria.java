package com.ecomerce.modelos;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/** Una sección del menú, por ejemplo "Remeras". */
@Entity
@Table(name = "categorias")
public class Categoria extends EntidadBase {

    @Column(nullable = false, length = 80)
    private String nombre;

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}
