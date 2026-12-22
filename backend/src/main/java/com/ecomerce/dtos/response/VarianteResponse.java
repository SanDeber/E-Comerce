package com.ecomerce.dtos.response;

/** Otro color del mismo artículo. El stock permite deshabilitar los colores agotados. */
public record VarianteResponse(Long id, String nombre, String color, int stock) {}
