package com.k4.logitrack.dto.response;

//Stock de un producto en una bodega
public record InventarioResponseDto(
        Long id,
        BodegaResumenResponseDto bodega,
        Long productoId,
        String producto,
        String categoria,
        Integer cantidad
) {
}
