package com.ecomerce.controladores;

import com.ecomerce.configuracion.respuesta.BaseResponse;
import com.ecomerce.dtos.request.CategoriaRequest;
import com.ecomerce.dtos.response.CategoriaResponse;
import com.ecomerce.dtos.response.PaginaResponse;
import com.ecomerce.servicios.interfaces.dominio.ICategoriaServicio;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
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

/** Administración de categorías. El menú que ve el cliente es una tarea aparte. */
@RestController
@RequestMapping("/api/admin/categorias")
@PreAuthorize("hasRole('ADMIN')")
public class CategoriaControlador {

    private final ICategoriaServicio servicio;

    public CategoriaControlador(ICategoriaServicio servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/{id}")
    BaseResponse<CategoriaResponse> obtener(@PathVariable Long id) {
        return BaseResponse.ok("Categoría encontrada", servicio.obtener(id));
    }

    @GetMapping
    BaseResponse<PaginaResponse<CategoriaResponse>> listar(
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "20") int tamanio) {
        return BaseResponse.ok("Listado de categorías", servicio.listar(pagina, tamanio));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    BaseResponse<CategoriaResponse> crear(@Valid @RequestBody CategoriaRequest request) {
        return BaseResponse.ok("Categoría creada", servicio.crear(request));
    }

    @PutMapping("/{id}")
    BaseResponse<CategoriaResponse> modificar(
            @PathVariable Long id, @Valid @RequestBody CategoriaRequest request) {
        return BaseResponse.ok("Categoría modificada", servicio.modificar(id, request));
    }

    @DeleteMapping("/{id}")
    BaseResponse<Void> eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
        return BaseResponse.ok("Categoría eliminada", null);
    }
}
