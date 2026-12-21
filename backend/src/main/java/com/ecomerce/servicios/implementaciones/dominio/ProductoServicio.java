package com.ecomerce.servicios.implementaciones.dominio;

import com.ecomerce.configuracion.errores.personalizados.RecursoNoEncontradoException;
import com.ecomerce.configuracion.errores.personalizados.SolicitudInvalidaException;
import com.ecomerce.dtos.request.ProductoRequest;
import com.ecomerce.dtos.response.ConfirmacionResponse;
import com.ecomerce.dtos.response.ProductoResponse;
import com.ecomerce.mappers.ProductoMapper;
import com.ecomerce.modelos.Categoria;
import com.ecomerce.modelos.GrupoVariantes;
import com.ecomerce.modelos.Producto;
import com.ecomerce.repositorios.CategoriaRepositorio;
import com.ecomerce.repositorios.GrupoVariantesRepositorio;
import com.ecomerce.repositorios.ProductoRepositorio;
import com.ecomerce.servicios.interfaces.dominio.IProductoServicio;
import com.ecomerce.servicios.interfaces.otros.IConfirmacionServicio;
import com.ecomerce.servicios.interfaces.otros.IImagenServicio;
import com.ecomerce.utilidades.TextoUtil;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ProductoServicio
        extends ServicioDominioBase<ProductoRequest, Producto, ProductoResponse>
        implements IProductoServicio {

    private final CategoriaRepositorio categorias;
    private final GrupoVariantesRepositorio grupos;
    private final IImagenServicio imagenes;
    private final IConfirmacionServicio confirmaciones;

    public ProductoServicio(
            ProductoRepositorio repositorio,
            ProductoMapper mapper,
            CategoriaRepositorio categorias,
            GrupoVariantesRepositorio grupos,
            IImagenServicio imagenes,
            IConfirmacionServicio confirmaciones) {
        super(repositorio, mapper, "Producto");
        this.categorias = categorias;
        this.grupos = grupos;
        this.imagenes = imagenes;
        this.confirmaciones = confirmaciones;
    }

    @Override
    public ProductoResponse crear(ProductoRequest request) {
        validar(request);
        Producto producto = mapper.aEntidad(request);
        producto.setCategoria(buscarCategoria(request));
        repositorio.save(producto);
        return guardarConVariantes(producto, request.variantes());
    }

    @Override
    public ProductoResponse modificar(Long id, ProductoRequest request) {
        Producto producto = buscarEntidad(id);
        validar(request);
        mapper.actualizarEntidad(request, producto);
        producto.setCategoria(buscarCategoria(request));
        return guardarConVariantes(producto, request.variantes());
    }

    /** Borrado lógico. Además lo saca de su grupo, así no aparece como variante de otros. */
    @Override
    public void eliminar(Long id) {
        Producto producto = buscarEntidad(id);
        GrupoVariantes grupo = producto.getGrupo();
        if (grupo != null) {
            grupo.quitar(producto);
            borrarSiSobra(grupo);
        }
        producto.marcarEliminado();
    }

    @Override
    @Transactional(readOnly = true)
    public ConfirmacionResponse pedirEliminacion(Long id) {
        buscarEntidad(id);
        return confirmaciones.pedir(accionEliminar(id));
    }

    @Override
    public void confirmarEliminacion(Long id, String codigo) {
        confirmaciones.validar(accionEliminar(id), codigo);
        eliminar(id);
    }

    private static String accionEliminar(Long id) {
        return "eliminar-producto:" + id;
    }

    /** Reglas que dependen de más de un campo o de las imágenes guardadas. */
    private void validar(ProductoRequest request) {
        if (request.talles().isEmpty() && request.stock() == null) {
            throw new SolicitudInvalidaException("Indicá el stock, o los talles con su stock");
        }
        if (!request.talles().isEmpty() && request.stock() != null) {
            throw new SolicitudInvalidaException(
                    "Si el producto tiene talles, el stock va en cada talle");
        }
        long distintos =
                request.talles().stream()
                        .map(t -> TextoUtil.normalizarTalle(t.talle()))
                        .distinct()
                        .count();
        if (distintos < request.talles().size()) {
            throw new SolicitudInvalidaException("Hay talles repetidos");
        }
        if (!request.imagenes().stream().allMatch(imagenes::existe)) {
            throw new SolicitudInvalidaException("Hay imágenes que no fueron subidas");
        }
    }

    private Categoria buscarCategoria(ProductoRequest request) {
        Long id = request.categoriaId();
        return categorias
                .findByIdAndEliminadoFalse(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría", id));
    }

    private ProductoResponse guardarConVariantes(Producto producto, List<Long> variantes) {
        definirVariantes(producto, variantes);
        return mapper.aResponse(repositorio.saveAndFlush(producto));
    }

    /**
     * Deja como variantes las de la lista: saca del grupo a las que ya no están y suma las
     * nuevas. Si una nueva ya tenía grupo, entra con todos sus colores, así alcanza con indicar
     * uno solo.
     */
    private void definirVariantes(Producto producto, List<Long> ids) {
        if (ids.contains(producto.getId())) {
            throw new SolicitudInvalidaException("Un producto no puede ser variante de sí mismo");
        }
        List<Producto> variantes = ids.stream().map(this::buscarEntidad).toList();
        GrupoVariantes grupo = producto.getGrupo();

        if (grupo != null) {
            for (Producto actual : grupo.getProductos()) {
                if (actual != producto && !variantes.contains(actual)) {
                    grupo.quitar(actual);
                }
            }
        } else if (!variantes.isEmpty()) {
            grupo = grupos.save(new GrupoVariantes());
            grupo.agregar(producto);
        }

        for (Producto variante : variantes) {
            GrupoVariantes anterior = variante.getGrupo();
            if (anterior == null) {
                grupo.agregar(variante);
            } else if (anterior != grupo) {
                anterior.getProductos().forEach(grupo::agregar);
                borrarSiSobra(anterior);
            }
        }
        if (grupo != null) {
            borrarSiSobra(grupo);
        }
    }

    /** Un grupo de un solo producto no tiene sentido. */
    private void borrarSiSobra(GrupoVariantes grupo) {
        if (grupo.getProductos().size() < 2) {
            grupo.getProductos().forEach(grupo::quitar);
            grupos.delete(grupo);
        }
    }
}
