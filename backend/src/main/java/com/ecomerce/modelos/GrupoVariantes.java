package com.ecomerce.modelos;

import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

/**
 * Une productos que son el mismo artículo en distintos colores. Cada color es un producto
 * completo; la tabla "variantes" guarda a qué grupo pertenece cada uno.
 */
@Entity
@Table(name = "grupos_variantes")
public class GrupoVariantes extends EntidadBase {

    @OneToMany(mappedBy = "grupo")
    @OrderBy("id")
    private List<Producto> productos = new ArrayList<>();

    public List<Producto> getProductos() {
        return List.copyOf(productos);
    }

    /** Suma el producto a este grupo y lo saca del que tenía. */
    public void agregar(Producto producto) {
        if (producto.getGrupo() == this) {
            return;
        }
        if (producto.getGrupo() != null) {
            producto.getGrupo().quitar(producto);
        }
        productos.add(producto);
        producto.setGrupo(this);
    }

    public void quitar(Producto producto) {
        productos.remove(producto);
        producto.setGrupo(null);
    }
}
