package com.k4.logitrack.dto.response;

import com.k4.logitrack.model.enums.Rol;

/*
 * {
 *   "token": "eyJhbGciOiJIUzI1NiJ9...",
 *   "tipo": "Bearer",
 *   "username": "admin",
 *   "rol": "ADMIN",
 *   "expiraEnMinutos": 30
 * }
 */
public record AuthResponseDto(
        String token,
        String tipo,
        String username,
        Rol rol,
        long expiraEnMinutos
) {
}
