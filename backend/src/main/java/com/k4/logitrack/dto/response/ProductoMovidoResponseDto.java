package com.k4.logitrack.dto.response;

/*
 * {
 *   "productoId": 7,
 *   "producto": "Resma de papel carta",
 *   "totalMovido": 500,
 *   "cantidadMovimientos": 3
 * }
 */
public record ProductoMovidoResponseDto(
        Long productoId,
        String producto,
        Long totalMovido,
        Long cantidadMovimientos
) {
}
