package com.k4.logitrack.security;

import com.k4.logitrack.exception.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

//Errores de seguridad antes de llegar al controller, con el mismo formato ErrorResponse.
//401: sin token o token vencido | 403: el rol no tiene permiso
@Component
@RequiredArgsConstructor
public class SecurityErrorHandler implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final ObjectMapper objectMapper;

    //401 - UNAUTHORIZED
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        String mensaje = request.getAttribute(JwtFilter.ATRIBUTO_TOKEN_INVALIDO) != null
                ? "El token es invalido o ya expiro. Inicia sesion nuevamente"
                : "Debes iniciar sesion y enviar el token (Authorization: Bearer <token>)";
        escribir(response, ErrorResponse.of(HttpStatus.UNAUTHORIZED, mensaje, "UNAUTHORIZED"));
    }

    //403 - FORBIDDEN
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException {
        escribir(response, ErrorResponse.of(HttpStatus.FORBIDDEN,
                "No tienes permisos para realizar esta accion", "ACCESS_DENIED"));
    }

    private void escribir(HttpServletResponse response, ErrorResponse error) throws IOException {
        response.setStatus(error.status());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        objectMapper.writeValue(response.getOutputStream(), error);
    }
}
