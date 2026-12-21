package com.ecomerce.dtos.response;

/**
 * @param referencia lo que se manda al crear o modificar un producto
 * @param url dirección para mostrar la imagen
 */
public record ImagenResponse(String referencia, String url) {}
