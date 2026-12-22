package com.ecomerce.controladores;

import com.ecomerce.configuracion.respuesta.BaseResponse;
import com.ecomerce.dtos.request.ProductoRequest;
import com.ecomerce.dtos.response.ConfirmacionResponse;
import com.ecomerce.dtos.response.PaginaResponse;
import com.ecomerce.dtos.response.ProductoResponse;
import com.ecomerce.servicios.interfaces.dominio.IProductoServicio;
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

/** Administración de productos. El catálogo que ve el cliente es una tarea aparte. */
@RestController
@RequestMapping("/api/admin/productos")
@PreAuthorize("hasRole('ADMIN')")
public class ProductoControlador {

    private final IProductoServicio servicio;

    public ProductoControlador(IProductoServicio servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/{id}")
    BaseResponse<ProductoResponse> obtener(@PathVariable Long id) {
        return BaseResponse.ok("Producto encontrado", servicio.obtener(id));
    }

    @GetMapping
    BaseResponse<PaginaResponse<ProductoResponse>> listar(
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "20") int tamanio) {
        return BaseResponse.ok("Listado de productos", servicio.listar(pagina, tamanio));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    BaseResponse<ProductoResponse> crear(@Valid @RequestBody ProductoRequest request) {
        return BaseResponse.ok("Producto creado", servicio.crear(request));
    }

    @PutMapping("/{id}")
    BaseResponse<ProductoResponse> modificar(
            @PathVariable Long id, @Valid @RequestBody ProductoRequest request) {
        return BaseResponse.ok("Producto modificado", servicio.modificar(id, request));
    }

    /** Primera confirmación: no elimina nada, devuelve un código. */
    @PostMapping("/{id}/eliminacion")
    BaseResponse<ConfirmacionResponse> pedirEliminacion(@PathVariable Long id) {
        return BaseResponse.ok(
                "Confirmá la eliminación con el código", servicio.pedirEliminacion(id));
    }

    /** Segunda confirmación: elimina con el código recibido. */
    @DeleteMapping("/{id}")
    BaseResponse<Void> eliminar(@PathVariable Long id, @RequestParam String codigo) {
        servicio.confirmarEliminacion(id, codigo);
        return BaseResponse.ok("Producto eliminado", null);
    }
}
