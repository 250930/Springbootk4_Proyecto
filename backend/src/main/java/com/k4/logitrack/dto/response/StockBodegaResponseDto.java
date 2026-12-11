package com.k4.logitrack.dto.response;

import java.math.BigDecimal;
import java.math.RoundingMode;

/*
 * {
 *   "bodegaId": 1,
 *   "bodega": "Bodega Central",
 *   "capacidad": 5000,
 *   "stockTotal": 289,
 *   "porcentajeOcupacion": 5.78
 * }
 */
public record StockBodegaResponseDto(
        Long bodegaId,
        String bodega,
        Integer capacidad,
        Long stockTotal,
        BigDecimal porcentajeOcupacion
) {
    //Lo usa la consulta del reporte (BodegaRepository) y calcula el % de ocupacion
    public StockBodegaResponseDto(Long bodegaId, String bodega, Integer capacidad, Long stockTotal) {
        this(bodegaId, bodega, capacidad, stockTotal, calcularPorcentaje(stockTotal, capacidad));
    }

    private static BigDecimal calcularPorcentaje(Long stockTotal, Integer capacidad) {
        if (stockTotal == null || capacidad == null || capacidad <= 0) return BigDecimal.ZERO;
        return BigDecimal.valueOf(stockTotal)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(capacidad), 2, RoundingMode.HALF_UP);
    }
}
