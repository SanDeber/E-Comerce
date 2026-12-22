package com.ecomerce.servicios.interfaces.otros;

import com.ecomerce.dtos.response.SesionResponse;
import com.ecomerce.modelos.Usuario;
import java.util.Optional;

public interface ITokenServicio {

    SesionResponse crearSesion(Usuario usuario);

    /** Anula el refresh token y devuelve el id de su usuario. Vacío si venció o ya se usó. */
    Optional<Long> consumirRefreshToken(String refreshToken);
}
