package com.ecomerce.dtos.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegistroRequest(
        @NotBlank(message = "El mail es obligatorio")
                @Email(message = "El mail no es válido")
                @Size(max = 254, message = "El mail es demasiado largo")
                String email,
        @NotBlank(message = "La contraseña es obligatoria")
                @Size(min = 8, max = 72, message = "La contraseña debe tener entre 8 y 72 caracteres")
                String contrasenia) {}
