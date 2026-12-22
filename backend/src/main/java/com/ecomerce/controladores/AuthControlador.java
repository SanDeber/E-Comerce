package com.ecomerce.controladores;

import com.ecomerce.configuracion.respuesta.BaseResponse;
import com.ecomerce.dtos.request.LoginRequest;
import com.ecomerce.dtos.request.RefreshRequest;
import com.ecomerce.dtos.request.RegistroRequest;
import com.ecomerce.dtos.response.SesionResponse;
import com.ecomerce.servicios.interfaces.otros.IAuthServicio;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Rutas públicas: no piden token. */
@RestController
@RequestMapping("/api/auth")
public class AuthControlador {

    private final IAuthServicio servicio;

    public AuthControlador(IAuthServicio servicio) {
        this.servicio = servicio;
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    BaseResponse<SesionResponse> registrar(@Valid @RequestBody RegistroRequest request) {
        return BaseResponse.ok("Cuenta creada", servicio.registrar(request));
    }

    @PostMapping("/login")
    BaseResponse<SesionResponse> iniciarSesion(@Valid @RequestBody LoginRequest request) {
        return BaseResponse.ok("Sesión iniciada", servicio.iniciarSesion(request));
    }

    @PostMapping("/refresh")
    BaseResponse<SesionResponse> renovar(@Valid @RequestBody RefreshRequest request) {
        return BaseResponse.ok("Sesión renovada", servicio.renovar(request));
    }
}
