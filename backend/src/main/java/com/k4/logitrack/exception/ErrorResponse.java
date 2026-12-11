package com.k4.logitrack.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Asi responden todos los errores de la API:
 * {
 *     "timestamp": "2026-12-04T20:15:30",
 *     "status": 404,
 *     "message": "Bodega con id 5 no encontrado(a)",
 *     "errorCode": "RESOURCE_NOT_FOUND",
 *     "errors": { "nombre": "El nombre es obligatorio" }   <- solo en errores de validacion
 * }
 */
@JsonInclude(JsonInclude.Include.NON_NULL) // si "errors" es null no se muestra
public record ErrorResponse(
        LocalDateTime timestamp,
        int status,
        String message,
        String errorCode,
        Map<String, String> errors
) {

    //Error sin detalle por campo
    public static ErrorResponse of(HttpStatus status, String message, String errorCode) {
        return new ErrorResponse(LocalDateTime.now(), status.value(), message, errorCode, null);
    }

    //Error con detalle por campo (validaciones)
    public static ErrorResponse of(HttpStatus status, String message, String errorCode, Map<String, String> errors) {
        return new ErrorResponse(LocalDateTime.now(), status.value(), message, errorCode, errors);
    }
}
