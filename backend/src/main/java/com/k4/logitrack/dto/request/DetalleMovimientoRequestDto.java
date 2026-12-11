package com.k4.logitrack.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Schema(description = "Producto y cantidad dentro de un movimiento")
public record DetalleMovimientoRequestDto(

        @Schema(description = "Id del producto", example = "1")
        @NotNull(message = "El id del producto es obligatorio")
        @Positive(message = "El id del producto debe ser positivo")
        Long productoId,

        @Schema(description = "Cantidad de unidades", example = "10")
        @NotNull(message = "La cantidad es obligatoria")
        @Min(value = 1, message = "La cantidad debe ser mayor a 0")
        @Max(value = 1000000, message = "La cantidad no puede superar 1.000.000 unidades")
        Integer cantidad
) {
}
