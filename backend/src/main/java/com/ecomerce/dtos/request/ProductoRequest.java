package com.ecomerce.dtos.request;

import com.ecomerce.modelos.Sexo;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;
import org.hibernate.validator.constraints.UniqueElements;

/**
 * Sirve para crear y para modificar. Al modificar reemplaza todo: lo opcional que no se manda
 * queda vacío.
 *
 * @param imagenes referencias que devuelve la subida de imágenes; la primera es la principal
 * @param talles si el producto tiene talles, cada uno con su stock
 * @param stock solo si el producto no tiene talles
 * @param destacado si aparece primero en el inicio de la tienda; si no se manda, es false
 * @param variantes ids de los productos que son el mismo artículo en otro color
 */
public record ProductoRequest(
        @NotBlank(message = "El nombre es obligatorio")
                @Size(max = 150, message = "El nombre es demasiado largo")
                String nombre,
        @Size(max = 2000, message = "La descripción es demasiado larga") String descripcion,
        @NotNull(message = "El precio es obligatorio")
                @Positive(message = "El precio debe ser mayor a cero")
                @Digits(
                        integer = 10,
                        fraction = 2,
                        message = "El precio admite hasta 10 enteros y 2 decimales")
                BigDecimal precio,
        @NotBlank(message = "El color es obligatorio")
                @Size(max = 50, message = "El color es demasiado largo")
                String color,
        @NotNull(message = "El sexo es obligatorio") Sexo sexo,
        @NotNull(message = "La categoría es obligatoria") Long categoriaId,
        @NotEmpty(message = "Tiene que tener al menos una imagen")
                @Size(max = 20, message = "Puede tener hasta 20 imágenes")
                @UniqueElements(message = "Hay imágenes repetidas")
                List<@NotBlank(message = "La imagen no es válida") String> imagenes,
        @Size(max = 50, message = "Puede tener hasta 50 talles")
                List<@NotNull(message = "El talle no es válido") @Valid TalleRequest> talles,
        @PositiveOrZero(message = "El stock no puede ser negativo") Integer stock,
        @PositiveOrZero(message = "El stock mínimo no puede ser negativo") Integer stockMinimo,
        Boolean destacado,
        @Size(max = 50, message = "Puede tener hasta 50 variantes")
                @UniqueElements(message = "Hay variantes repetidas")
                List<@NotNull(message = "La variante no es válida") Long> variantes) {

    /** Lo opcional que no se manda toma su valor por defecto, así nunca es null. */
    public ProductoRequest {
        destacado = destacado != null && destacado;
        talles = talles == null ? List.of() : talles;
        variantes = variantes == null ? List.of() : variantes;
    }
}
