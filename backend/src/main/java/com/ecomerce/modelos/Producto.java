package com.ecomerce.modelos;

import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.hibernate.annotations.ColumnDefault;

/** Un producto en un color. Los otros colores son productos aparte, unidos por el grupo. */
@Entity
@Table(name = "productos")
public class Producto extends EntidadBase {

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(length = 2000)
    private String descripcion;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal precio;

    @Column(nullable = false, length = 50)
    private String color;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Sexo sexo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    /** Solo para productos sin talles. Si tiene talles es null y el stock está en cada uno. */
    private Integer stock;

    /** Opcional. Por debajo de este número el producto cuenta como "poco stock". */
    private Integer stockMinimo;

    /** Los destacados aparecen primero en el inicio de la tienda. */
    @Column(nullable = false)
    @ColumnDefault("false")
    private boolean destacado;

    /** Referencias a las imágenes, en el orden en que se muestran. */
    @ElementCollection
    @CollectionTable(name = "producto_imagenes", joinColumns = @JoinColumn(name = "producto_id"))
    @OrderColumn(name = "orden")
    @Column(name = "referencia", nullable = false)
    private List<String> imagenes = new ArrayList<>();

    @OneToMany(mappedBy = "producto", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<ProductoTalle> talles = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinTable(
            name = "variantes",
            joinColumns = @JoinColumn(name = "producto_id"),
            inverseJoinColumns = @JoinColumn(name = "grupo_id"))
    private GrupoVariantes grupo;

    /** Unidades disponibles, sumando todos los talles si los tiene. */
    public int getStockTotal() {
        return talles.isEmpty()
                ? (stock == null ? 0 : stock)
                : talles.stream().mapToInt(ProductoTalle::getStock).sum();
    }

    /**
     * Deja exactamente estos talles. Los que ya existían conservan su registro y solo cambian
     * el stock.
     */
    public void definirTalles(Map<String, Integer> stockPorTalle) {
        talles.removeIf(t -> !stockPorTalle.containsKey(t.getTalle()));
        stockPorTalle.forEach(
                (talle, cantidad) ->
                        talles.stream()
                                .filter(t -> t.getTalle().equals(talle))
                                .findFirst()
                                .ifPresentOrElse(
                                        t -> t.setStock(cantidad),
                                        () -> talles.add(new ProductoTalle(this, talle, cantidad))));
    }

    public void definirImagenes(List<String> referencias) {
        imagenes.clear();
        imagenes.addAll(referencias);
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public Sexo getSexo() {
        return sexo;
    }

    public void setSexo(Sexo sexo) {
        this.sexo = sexo;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public Integer getStockMinimo() {
        return stockMinimo;
    }

    public void setStockMinimo(Integer stockMinimo) {
        this.stockMinimo = stockMinimo;
    }

    public boolean isDestacado() {
        return destacado;
    }

    public void setDestacado(boolean destacado) {
        this.destacado = destacado;
    }

    public List<String> getImagenes() {
        return List.copyOf(imagenes);
    }

    public List<ProductoTalle> getTalles() {
        return List.copyOf(talles);
    }

    public GrupoVariantes getGrupo() {
        return grupo;
    }

    /** Usar GrupoVariantes.agregar y quitar, que mantienen los dos lados iguales. */
    void setGrupo(GrupoVariantes grupo) {
        this.grupo = grupo;
    }
}
