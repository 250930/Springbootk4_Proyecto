package com.k4.logitrack.dto.request;

import com.k4.logitrack.model.enums.TipoMovimiento;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

/*
 * La fecha y el usuario no se envian, los pone el sistema.
 * ENTRADA: solo destino | SALIDA: solo origen | TRANSFERENCIA: los dos y distintos
 * {
 *   "tipo": "TRANSFERENCIA",
 *   "bodegaOrigenId": 1,
 *   "bodegaDestinoId": 2,
 *   "detalles": [ { "productoId": 3, "cantidad": 10 } ]
 * }
 */
@Schema(description = "Datos para registrar una entrada, salida o transferencia")
public record MovimientoRequestDto(

        @Schema(description = "Tipo de movimiento", example = "TRANSFERENCIA")
        @NotNull(message = "El tipo de movimiento es obligatorio (ENTRADA, SALIDA o TRANSFERENCIA)")
        TipoMovimiento tipo,

        @Schema(description = "Bodega de donde sale la mercancia (SALIDA y TRANSFERENCIA)", example = "1")
        @Positive(message = "El id de la bodega origen debe ser positivo")
        Long bodegaOrigenId,

        @Schema(description = "Bodega a donde llega la mercancia (ENTRADA y TRANSFERENCIA)", example = "2")
        @Positive(message = "El id de la bodega destino debe ser positivo")
        Long bodegaDestinoId,

        @Schema(description = "Productos y cantidades del movimiento")
        @NotEmpty(message = "El movimiento debe tener al menos un producto")
        @Size(max = 100, message = "Un movimiento puede tener maximo 100 productos")
        List<@Valid @NotNull(message = "El detalle no puede ser nulo") DetalleMovimientoRequestDto> detalles
) {
}
