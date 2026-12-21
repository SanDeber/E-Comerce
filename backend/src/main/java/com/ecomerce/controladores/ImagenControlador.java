package com.ecomerce.controladores;

import com.ecomerce.configuracion.respuesta.BaseResponse;
import com.ecomerce.dtos.response.ImagenResponse;
import com.ecomerce.servicios.interfaces.otros.IImagenServicio;
import java.io.IOException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/** Las imágenes se suben primero y después se usa su referencia en el producto. */
@RestController
@RequestMapping("/api/imagenes")
@PreAuthorize("hasRole('ADMIN')")
public class ImagenControlador {

    private final IImagenServicio servicio;

    public ImagenControlador(IImagenServicio servicio) {
        this.servicio = servicio;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    BaseResponse<ImagenResponse> subir(@RequestPart("archivo") MultipartFile archivo)
            throws IOException {
        String referencia = servicio.guardar(archivo.getBytes());
        return BaseResponse.ok(
                "Imagen subida", new ImagenResponse(referencia, servicio.url(referencia)));
    }
}
