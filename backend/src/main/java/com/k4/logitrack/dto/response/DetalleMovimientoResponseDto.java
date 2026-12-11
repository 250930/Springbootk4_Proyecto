package com.k4.logitrack.dto.response;

public record DetalleMovimientoResponseDto(
        Long id,
        Long productoId,
        String producto,
        Integer cantidad
) {
}
