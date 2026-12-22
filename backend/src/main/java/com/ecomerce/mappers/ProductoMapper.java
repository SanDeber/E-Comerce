package com.ecomerce.mappers;

import com.ecomerce.dtos.request.ProductoRequest;
import com.ecomerce.dtos.request.TalleRequest;
import com.ecomerce.dtos.response.ImagenResponse;
import com.ecomerce.dtos.response.ProductoResponse;
import com.ecomerce.dtos.response.TalleResponse;
import com.ecomerce.dtos.response.VarianteResponse;
import com.ecomerce.modelos.Producto;
import com.ecomerce.servicios.interfaces.otros.IImagenServicio;
import com.ecomerce.utilidades.TextoUtil;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

/**
 * La categoría y las variantes no se copian acá porque hay que buscarlas en la base: lo hace el
 * servicio.
 */
@Component
public class ProductoMapper implements MapperBase<ProductoRequest, Producto, ProductoResponse> {

    private final IImagenServicio imagenes;
    private final CategoriaMapper categorias;

    public ProductoMapper(IImagenServicio imagenes, CategoriaMapper categorias) {
        this.imagenes = imagenes;
        this.categorias = categorias;
    }

    @Override
    public Producto aEntidad(ProductoRequest request) {
        Producto producto = new Producto();
        actualizarEntidad(request, producto);
        return producto;
    }

    @Override
    public void actualizarEntidad(ProductoRequest request, Producto producto) {
        producto.setNombre(TextoUtil.limpiar(request.nombre()));
        producto.setDescripcion(TextoUtil.limpiar(request.descripcion()));
        producto.setPrecio(request.precio());
        producto.setColor(TextoUtil.limpiar(request.color()));
        producto.setSexo(request.sexo());
        producto.setStock(request.stock());
        producto.setStockMinimo(request.stockMinimo());
        producto.setDestacado(request.destacado());
        producto.definirImagenes(request.imagenes());

        Map<String, Integer> stockPorTalle = new LinkedHashMap<>();
        for (TalleRequest talle : request.talles()) {
            stockPorTalle.put(TextoUtil.normalizarTalle(talle.talle()), talle.stock());
        }
        producto.definirTalles(stockPorTalle);
    }

    @Override
    public ProductoResponse aResponse(Producto producto) {
        return new ProductoResponse(
                producto.getId(),
                producto.getNombre(),
                producto.getDescripcion(),
                producto.getPrecio(),
                producto.getColor(),
                producto.getSexo(),
                categorias.aResponse(producto.getCategoria()),
                producto.getImagenes().stream()
                        .map(ref -> new ImagenResponse(ref, imagenes.url(ref)))
                        .toList(),
                producto.getTalles().stream()
                        .map(t -> new TalleResponse(t.getTalle(), t.getStock()))
                        .toList(),
                producto.getStockTotal(),
                producto.getStockMinimo(),
                producto.isDestacado(),
                variantes(producto),
                producto.getFechaCreacion(),
                producto.getFechaModificacion());
    }

    private static List<VarianteResponse> variantes(Producto producto) {
        if (producto.getGrupo() == null) {
            return List.of();
        }
        return producto.getGrupo().getProductos().stream()
                .filter(p -> !p.getId().equals(producto.getId()))
                .map(
                        p ->
                                new VarianteResponse(
                                        p.getId(), p.getNombre(), p.getColor(), p.getStockTotal()))
                .toList();
    }
}
