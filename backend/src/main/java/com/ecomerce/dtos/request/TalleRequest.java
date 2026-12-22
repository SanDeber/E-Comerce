package com.ecomerce.dtos.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record TalleRequest(
        @NotBlank(message = "El talle es obligatorio")
                @Size(max = 20, message = "El talle es demasiado largo")
                String talle,
        @NotNull(message = "El stock del talle es obligatorio")
                @PositiveOrZero(message = "El stock no puede ser negativo")
                Integer stock) {}
