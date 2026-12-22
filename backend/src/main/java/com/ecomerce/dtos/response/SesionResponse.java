package com.ecomerce.dtos.response;

import com.ecomerce.modelos.Rol;
import java.time.Instant;

/**
 * Lo que recibe la web al registrarse, iniciar sesión o renovar.
 *
 * @param token va en el encabezado "Authorization: Bearer ..." de cada petición
 * @param refreshToken sirve una sola vez, para pedir una sesión nueva
 */
public record SesionResponse(
        String token,
        Instant tokenVence,
        String refreshToken,
        Instant refreshTokenVence,
        String email,
        Rol rol) {}
