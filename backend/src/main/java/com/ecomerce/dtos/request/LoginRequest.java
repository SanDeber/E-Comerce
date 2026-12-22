package com.ecomerce.dtos.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank(message = "El mail es obligatorio")
                @Size(max = 254, message = "El mail es demasiado largo")
                String email,
        @NotBlank(message = "La contraseña es obligatoria")
                @Size(max = 72, message = "La contraseña es demasiado larga")
                String contrasenia) {}
