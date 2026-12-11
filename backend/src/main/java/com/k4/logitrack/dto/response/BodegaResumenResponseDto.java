package com.k4.logitrack.dto.response;

//Solo id y nombre, para mostrar la bodega dentro de movimientos e inventario
public record BodegaResumenResponseDto(
        Long id,
        String nombre
) {
}
