package com.k4.logitrack.dto.response;

import com.k4.logitrack.model.enums.TipoOperacion;

import java.time.LocalDateTime;
import java.util.Map;

/*
 * {
 *   "id": 15,
 *   "tipoOperacion": "UPDATE",
 *   "fechaHora": "2026-12-04T10:20:00",
 *   "usuario": "admin",
 *   "entidad": "Producto",
 *   "entidadId": 3,
 *   "valoresAnteriores": { "id": 3, "nombre": "Teclado mecanico", "precio": 180000.00, ... },
 *   "valoresNuevos":     { "id": 3, "nombre": "Teclado mecanico", "precio": 195000.00, ... }
 * }
 */
public record AuditoriaResponseDto(
        Long id,
        TipoOperacion tipoOperacion,
        LocalDateTime fechaHora,
        String usuario,
        String entidad,
        Long entidadId,
        Map<String, Object> valoresAnteriores,
        Map<String, Object> valoresNuevos
) {
}
