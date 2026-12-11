package com.k4.logitrack.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos para crear o actualizar una bodega")
public record BodegaRequestDto(

        @Schema(description = "Nombre de la bodega (unico)", example = "Bodega Sur")
        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
        String nombre,

        @Schema(description = "Ciudad y direccion de la bodega", example = "Cali - Zona Industrial Acopi")
        @NotBlank(message = "La ubicacion es obligatoria")
        @Size(min = 2, max = 150, message = "La ubicacion debe tener entre 2 y 150 caracteres")
        String ubicacion,

        @Schema(description = "Capacidad maxima en unidades", example = "2500")
        @NotNull(message = "La capacidad es obligatoria")
        @Min(value = 1, message = "La capacidad debe ser mayor a 0")
        @Max(value = 1000000, message = "La capacidad no puede superar 1.000.000 unidades")
        Integer capacidad,

        @Schema(description = "Nombre del encargado de la bodega", example = "Maria Lopez")
        @NotBlank(message = "El encargado es obligatorio")
        @Size(min = 2, max = 100, message = "El encargado debe tener entre 2 y 100 caracteres")
        String encargado
) {
}
