package com.ecomerce.modelos;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/** Un talle de un producto, con su propio stock. */
@Entity
@Table(
        name = "producto_talles",
        uniqueConstraints = @UniqueConstraint(columnNames = {"producto_id", "talle"}))
public class ProductoTalle extends EntidadBase {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    @Column(nullable = false, length = 20)
    private String talle;

    @Column(nullable = false)
    private int stock;

    protected ProductoTalle() {}

    ProductoTalle(Producto producto, String talle, int stock) {
        this.producto = producto;
        this.talle = talle;
        this.stock = stock;
    }

    public String getTalle() {
        return talle;
    }

    public int getStock() {
        return stock;
    }

    void setStock(int stock) {
        this.stock = stock;
    }
}
