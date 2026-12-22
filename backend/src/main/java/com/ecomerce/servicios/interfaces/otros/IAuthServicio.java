package com.ecomerce.servicios.interfaces.otros;

import com.ecomerce.dtos.request.LoginRequest;
import com.ecomerce.dtos.request.RefreshRequest;
import com.ecomerce.dtos.request.RegistroRequest;
import com.ecomerce.dtos.response.SesionResponse;

public interface IAuthServicio {

    SesionResponse registrar(RegistroRequest request);

    SesionResponse iniciarSesion(LoginRequest request);

    /** Cambia un refresh token vigente por una sesión nueva. */
    SesionResponse renovar(RefreshRequest request);
}
