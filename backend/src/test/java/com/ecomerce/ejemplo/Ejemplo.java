package com.ecomerce.ejemplo;

import com.ecomerce.configuracion.respuesta.BaseResponse;
import com.ecomerce.dtos.response.PaginaResponse;
import com.ecomerce.mappers.MapperBase;
import com.ecomerce.modelos.EntidadBase;
import com.ecomerce.repositorios.RepositorioBase;
import com.ecomerce.servicios.implementaciones.dominio.ServicioDominioBase;
import com.ecomerce.servicios.interfaces.dominio.IServicioDominio;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Entidad inventada que recorre todas las capas. Solo existe en las pruebas y sirve de
 * modelo para armar una entidad real (en el código real, cada clase va en su carpeta).
 */
@Entity
public class Ejemplo extends EntidadBase {

    @Column(nullable = false, unique = true)
    String nombre;
}

record EjemploRequest(@NotBlank(message = "El nombre es obligatorio") String nombre) {}

record EjemploResponse(Long id, String nombre) {}

interface EjemploRepositorio extends RepositorioBase<Ejemplo> {}

@Component
class EjemploMapper implements MapperBase<EjemploRequest, Ejemplo, EjemploResponse> {

    @Override
    public Ejemplo aEntidad(EjemploRequest request) {
        Ejemplo entidad = new Ejemplo();
        actualizarEntidad(request, entidad);
        return entidad;
    }

    @Override
    public void actualizarEntidad(EjemploRequest request, Ejemplo entidad) {
        entidad.nombre = request.nombre();
    }

    @Override
    public EjemploResponse aResponse(Ejemplo entidad) {
        return new EjemploResponse(entidad.getId(), entidad.nombre);
    }
}

interface IEjemploServicio extends IServicioDominio<EjemploRequest, EjemploResponse> {}

@Service
class EjemploServicio extends ServicioDominioBase<EjemploRequest, Ejemplo, EjemploResponse>
        implements IEjemploServicio {

    EjemploServicio(EjemploRepositorio repositorio, EjemploMapper mapper) {
        super(repositorio, mapper, "Ejemplo");
    }
}

@RestController
@RequestMapping("/api/ejemplos")
class EjemploControlador {

    private final IEjemploServicio servicio;

    EjemploControlador(IEjemploServicio servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/{id}")
    BaseResponse<EjemploResponse> obtener(@PathVariable Long id) {
        return BaseResponse.ok("Ejemplo encontrado", servicio.obtener(id));
    }

    @GetMapping
    BaseResponse<PaginaResponse<EjemploResponse>> listar(
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "20") int tamanio) {
        return BaseResponse.ok("Listado de ejemplos", servicio.listar(pagina, tamanio));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    BaseResponse<EjemploResponse> crear(@Valid @RequestBody EjemploRequest request) {
        return BaseResponse.ok("Ejemplo creado", servicio.crear(request));
    }

    @PutMapping("/{id}")
    BaseResponse<EjemploResponse> modificar(
            @PathVariable Long id, @Valid @RequestBody EjemploRequest request) {
        return BaseResponse.ok("Ejemplo modificado", servicio.modificar(id, request));
    }

    @DeleteMapping("/{id}")
    BaseResponse<Void> eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
        return BaseResponse.ok("Ejemplo eliminado", null);
    }

    @GetMapping("/solo-admin")
    @PreAuthorize("hasRole('ADMIN')")
    BaseResponse<Void> soloAdmin() {
        return BaseResponse.ok("Hola admin", null);
    }

    @GetMapping("/falla")
    BaseResponse<Void> falla() {
        throw new IllegalStateException("detalle interno");
    }
}
