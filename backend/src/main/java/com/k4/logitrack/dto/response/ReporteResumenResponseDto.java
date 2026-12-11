package com.k4.logitrack.dto.response;

import java.time.LocalDateTime;
import java.util.List;

/*
 * {
 *   "fechaGeneracion": "2026-12-07T10:30:00",
 *   "totalBodegas": 3,
 *   "totalProductos": 8,
 *   "totalUnidades": 598,
 *   "totalMovimientos": 6,
 *   "stockPorBodega": [ ... ],
 *   "productosMasMovidos": [ ... ]
 * }
 */
public record ReporteResumenResponseDto(
        LocalDateTime fechaGeneracion,
        Long totalBodegas,
        Long totalProductos,
        Long totalUnidades,
        Long totalMovimientos,
        List<StockBodegaResponseDto> stockPorBodega,
        List<ProductoMovidoResponseDto> productosMasMovidos
) {
}
