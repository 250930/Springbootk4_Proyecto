package com.k4.logitrack.dto.response;

import com.k4.logitrack.model.enums.Rol;

//Nunca se devuelve la contrasena
public record UsuarioResponseDto(
        Long id,
        String nombre,
        String username,
        Rol rol
) {
}
