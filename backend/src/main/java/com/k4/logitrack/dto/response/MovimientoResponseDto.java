package com.k4.logitrack.dto.response;

import com.k4.logitrack.model.enums.TipoMovimiento;

import java.time.LocalDateTime;
import java.util.List;

/*
 * {
 *   "id": 7,
 *   "fecha": "2026-12-04T10:15:00",
 *   "tipo": "TRANSFERENCIA",
 *   "usuario": "empleado",
 *   "bodegaOrigen":  { "id": 1, "nombre": "Bodega Central" },
 *   "bodegaDestino": { "id": 2, "nombre": "Bodega Norte" },
 *   "detalles": [ { "id": 16, "productoId": 3, "producto": "Teclado mecanico", "cantidad": 10 } ],
 *   "totalUnidades": 10
 * }
 */
public record MovimientoResponseDto(
        Long id,
        LocalDateTime fecha,
        TipoMovimiento tipo,
        String usuario,
        BodegaResumenResponseDto bodegaOrigen,
        BodegaResumenResponseDto bodegaDestino,
        List<DetalleMovimientoResponseDto> detalles,
        Integer totalUnidades
) {
}
