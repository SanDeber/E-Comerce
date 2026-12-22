package com.ecomerce.dtos.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoriaRequest(
        @NotBlank(message = "El nombre es obligatorio")
                @Size(max = 80, message = "El nombre es demasiado largo")
                String nombre) {}
