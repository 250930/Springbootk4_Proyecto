package com.k4.logitrack.mapper;

import com.k4.logitrack.dto.response.BodegaResumenResponseDto;
import com.k4.logitrack.dto.response.InventarioResponseDto;
import com.k4.logitrack.model.Bodega;
import com.k4.logitrack.model.Inventario;
import com.k4.logitrack.model.Producto;
import org.springframework.stereotype.Component;

@Component
public class InventarioMapper {

    // Crea el registro de inventario de un producto en una bodega (inicia en 0)
    public Inventario crearEntidad(Bodega bodega, Producto producto) {
        Inventario inventario = new Inventario();
        inventario.setBodega(bodega);
        inventario.setProducto(producto);
        inventario.setCantidad(0);
        return inventario;
    }

    // ENTIDAD A DTO
    public InventarioResponseDto entityToDto(Inventario inventario) {
        if (inventario == null) return null;
        Bodega b = inventario.getBodega();
        Producto p = inventario.getProducto();
        return new InventarioResponseDto(inventario.getId(),
                new BodegaResumenResponseDto(b.getId(), b.getNombre()),
                p.getId(), p.getNombre(), p.getCategoria(), inventario.getCantidad());
    }
}
