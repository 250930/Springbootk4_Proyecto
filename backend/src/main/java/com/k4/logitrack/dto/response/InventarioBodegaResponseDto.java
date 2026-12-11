package com.k4.logitrack.dto.response;

import java.util.List;

/*
 * {
 *   "bodegaId": 1,
 *   "bodega": "Bodega Central",
 *   "capacidad": 5000,
 *   "unidadesOcupadas": 289,
 *   "unidadesDisponibles": 4711,
 *   "productos": [ ... ]
 * }
 */
public record InventarioBodegaResponseDto(
        Long bodegaId,
        String bodega,
        Integer capacidad,
        Long unidadesOcupadas,
        Long unidadesDisponibles,
        List<InventarioResponseDto> productos
) {
}
