package com.ecomerce.servicios.implementaciones.dominio;

import com.ecomerce.configuracion.errores.personalizados.ConflictoException;
import com.ecomerce.dtos.request.CategoriaRequest;
import com.ecomerce.dtos.response.CategoriaResponse;
import com.ecomerce.mappers.CategoriaMapper;
import com.ecomerce.modelos.Categoria;
import com.ecomerce.repositorios.CategoriaRepositorio;
import com.ecomerce.repositorios.ProductoRepositorio;
import com.ecomerce.servicios.interfaces.dominio.ICategoriaServicio;
import com.ecomerce.utilidades.TextoUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CategoriaServicio
        extends ServicioDominioBase<CategoriaRequest, Categoria, CategoriaResponse>
        implements ICategoriaServicio {

    private final CategoriaRepositorio categorias;
    private final ProductoRepositorio productos;

    public CategoriaServicio(
            CategoriaRepositorio categorias,
            CategoriaMapper mapper,
            ProductoRepositorio productos) {
        super(categorias, mapper, "Categoría");
        this.categorias = categorias;
        this.productos = productos;
    }

    @Override
    public CategoriaResponse crear(CategoriaRequest request) {
        validarNombre(request, null);
        return super.crear(request);
    }

    @Override
    public CategoriaResponse modificar(Long id, CategoriaRequest request) {
        validarNombre(request, id);
        return super.modificar(id, request);
    }

    @Override
    public void eliminar(Long id) {
        if (productos.existsByCategoriaIdAndEliminadoFalse(id)) {
            throw new ConflictoException(
                    "La categoría tiene productos. Pasalos a otra antes de eliminarla");
        }
        super.eliminar(id);
    }

    private void validarNombre(CategoriaRequest request, Long idPropio) {
        categorias
                .findFirstByNombreIgnoreCaseAndEliminadoFalse(TextoUtil.limpiar(request.nombre()))
                .filter(c -> !c.getId().equals(idPropio))
                .ifPresent(
                        c -> {
                            throw new ConflictoException("Ya existe una categoría con ese nombre");
                        });
    }
}
