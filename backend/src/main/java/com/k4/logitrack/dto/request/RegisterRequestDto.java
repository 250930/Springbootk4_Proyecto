package com.k4.logitrack.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

//El rol no se envia: todo usuario nuevo queda como EMPLEADO (el admin viene de data.sql)
@Schema(description = "Datos para registrar un empleado")
public record RegisterRequestDto(

        @Schema(description = "Nombre completo", example = "Juan Perez")
        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
        String nombre,

        @Schema(description = "Usuario para iniciar sesion (letras, numeros, punto, guion y guion bajo)",
                example = "jperez")
        @NotBlank(message = "El usuario es obligatorio")
        @Size(min = 4, max = 50, message = "El usuario debe tener entre 4 y 50 caracteres")
        @Pattern(regexp = "^[a-zA-Z0-9._-]+$",
                message = "El usuario solo puede tener letras, numeros, punto, guion y guion bajo")
        String username,

        @Schema(description = "Contrasena (minimo 6 caracteres)", example = "clave123")
        @NotBlank(message = "La contrasena es obligatoria")
        @Size(min = 6, max = 72, message = "La contrasena debe tener entre 6 y 72 caracteres")
        String password
) {
}
