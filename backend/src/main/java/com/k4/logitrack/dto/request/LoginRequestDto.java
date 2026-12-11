package com.k4.logitrack.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Credenciales para iniciar sesion")
public record LoginRequestDto(

        @Schema(description = "Usuario", example = "admin")
        @NotBlank(message = "El usuario es obligatorio")
        String username,

        @Schema(description = "Contrasena", example = "admin123")
        @NotBlank(message = "La contrasena es obligatoria")
        String password
) {
}
