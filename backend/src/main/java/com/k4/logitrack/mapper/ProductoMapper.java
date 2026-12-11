package com.k4.logitrack.mapper;

import com.k4.logitrack.dto.request.ProductoRequestDto;
import com.k4.logitrack.dto.response.ProductoResponseDto;
import com.k4.logitrack.model.Producto;
import org.springframework.stereotype.Component;

@Component
public class ProductoMapper {

    // DTO A ENTIDAD (el id lo genera la BD y el stock inicia en 0)
    public Producto dtoToEntity(ProductoRequestDto dto) {
        if (dto == null) return null;
        Producto p = new Producto();
        p.setNombre(dto.nombre().trim());
        p.setCategoria(dto.categoria().trim());
        p.setPrecio(dto.precio());
        p.setStock(0);
        return p;
    }

    // ENTIDAD A DTO
    public ProductoResponseDto entityToDto(Producto producto) {
        if (producto == null) return null;
        return new ProductoResponseDto(producto.getId(), producto.getNombre(), producto.getCategoria(),
                producto.getStock(), producto.getPrecio());
    }

    // ACTUALIZAR LA ENTIDAD CON EL DTO (el stock no se toca)
    public void updateEntityFromDto(ProductoRequestDto dto, Producto p) {
        if (dto == null || p == null) return;
        p.setNombre(dto.nombre().trim());
        p.setCategoria(dto.categoria().trim());
        p.setPrecio(dto.precio());
    }
}
