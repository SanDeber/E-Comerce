package com.ecomerce.mappers;

import com.ecomerce.dtos.request.CategoriaRequest;
import com.ecomerce.dtos.response.CategoriaResponse;
import com.ecomerce.modelos.Categoria;
import com.ecomerce.utilidades.TextoUtil;
import org.springframework.stereotype.Component;

@Component
public class CategoriaMapper
        implements MapperBase<CategoriaRequest, Categoria, CategoriaResponse> {

    @Override
    public Categoria aEntidad(CategoriaRequest request) {
        Categoria categoria = new Categoria();
        actualizarEntidad(request, categoria);
        return categoria;
    }

    @Override
    public void actualizarEntidad(CategoriaRequest request, Categoria categoria) {
        categoria.setNombre(TextoUtil.limpiar(request.nombre()));
    }

    @Override
    public CategoriaResponse aResponse(Categoria categoria) {
        return new CategoriaResponse(categoria.getId(), categoria.getNombre());
    }
}
