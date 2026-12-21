package com.ecomerce.servicios.implementaciones.dominio;

import com.ecomerce.configuracion.errores.personalizados.RecursoNoEncontradoException;
import com.ecomerce.dtos.response.PaginaResponse;
import com.ecomerce.mappers.MapperBase;
import com.ecomerce.modelos.EntidadBase;
import com.ecomerce.repositorios.RepositorioBase;
import com.ecomerce.servicios.interfaces.dominio.IServicioDominio;
import com.ecomerce.utilidades.PaginacionUtil;
import org.springframework.transaction.annotation.Transactional;

/**
 * Get, post, put y delete ya resueltos. Cada servicio de dominio la extiende y solo
 * sobrescribe lo que tenga reglas propias.
 */
@Transactional
public abstract class ServicioDominioBase<Q, E extends EntidadBase, R>
        implements IServicioDominio<Q, R> {

    protected final RepositorioBase<E> repositorio;
    protected final MapperBase<Q, E, R> mapper;
    private final String nombreRecurso;

    /** @param nombreRecurso nombre que aparece en los mensajes de error, por ejemplo "Producto" */
    protected ServicioDominioBase(
            RepositorioBase<E> repositorio, MapperBase<Q, E, R> mapper, String nombreRecurso) {
        this.repositorio = repositorio;
        this.mapper = mapper;
        this.nombreRecurso = nombreRecurso;
    }

    @Override
    @Transactional(readOnly = true)
    public R obtener(Long id) {
        return mapper.aResponse(buscarEntidad(id));
    }

    @Override
    @Transactional(readOnly = true)
    public PaginaResponse<R> listar(int pagina, int tamanio) {
        return PaginaResponse.de(
                repositorio
                        .findAllByEliminadoFalse(PaginacionUtil.crear(pagina, tamanio))
                        .map(mapper::aResponse));
    }

    @Override
    public R crear(Q request) {
        return mapper.aResponse(repositorio.save(mapper.aEntidad(request)));
    }

    @Override
    public R modificar(Long id, Q request) {
        E entidad = buscarEntidad(id);
        mapper.actualizarEntidad(request, entidad);
        return mapper.aResponse(repositorio.saveAndFlush(entidad));
    }

    @Override
    public void eliminar(Long id) {
        buscarEntidad(id).marcarEliminado();
    }

    protected E buscarEntidad(Long id) {
        return repositorio
                .findByIdAndEliminadoFalse(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(nombreRecurso, id));
    }
}
