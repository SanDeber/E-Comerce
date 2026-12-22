package com.ecomerce.dtos.response;

import com.ecomerce.modelos.Sexo;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/** @param stock total disponible, sumando todos los talles si los tiene */
public record ProductoResponse(
        Long id,
        String nombre,
        String descripcion,
        BigDecimal precio,
        String color,
        Sexo sexo,
        CategoriaResponse categoria,
        List<ImagenResponse> imagenes,
        List<TalleResponse> talles,
        int stock,
        Integer stockMinimo,
        boolean destacado,
        List<VarianteResponse> variantes,
        Instant fechaCreacion,
        Instant fechaModificacion) {}
