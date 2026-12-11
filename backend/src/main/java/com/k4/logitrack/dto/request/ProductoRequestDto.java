package com.k4.logitrack.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

//El stock no se envia: empieza en 0 y cambia con los movimientos
@Schema(description = "Datos para crear o actualizar un producto (el stock se maneja con movimientos)")
public record ProductoRequestDto(

        @Schema(description = "Nombre del producto (unico)", example = "Disco SSD 1TB")
        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
        String nombre,

        @Schema(description = "Categoria del producto", example = "Tecnologia")
        @NotBlank(message = "La categoria es obligatoria")
        @Size(min = 2, max = 50, message = "La categoria debe tener entre 2 y 50 caracteres")
        String categoria,

        @Schema(description = "Precio unitario", example = "320000.00")
        @NotNull(message = "El precio es obligatorio")
        @DecimalMin(value = "0.01", message = "El precio debe ser mayor a 0")
        @Digits(integer = 10, fraction = 2, message = "El precio admite maximo 10 enteros y 2 decimales")
        BigDecimal precio
) {
}
