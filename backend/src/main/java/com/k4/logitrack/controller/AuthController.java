package com.k4.logitrack.controller;

import com.k4.logitrack.dto.request.LoginRequestDto;
import com.k4.logitrack.dto.request.RegisterRequestDto;
import com.k4.logitrack.dto.response.AuthResponseDto;
import com.k4.logitrack.dto.response.UsuarioResponseDto;
import com.k4.logitrack.exception.ErrorResponse;
import com.k4.logitrack.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

//Login y registro, no necesitan token
@Tag(name = "Autenticacion", description = "Login y registro de usuarios (JWT)")
@SecurityRequirements // en Swagger estas rutas no piden token
@RestController
//http://localhost:8080/auth
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    //http://localhost:8080/auth/login
    @Operation(summary = "Iniciar sesion",
            description = "Devuelve el token JWT. Usuarios de prueba: admin/admin123 (ADMIN), empleado/empleado123 (EMPLEADO).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Login correcto, devuelve el token"),
            @ApiResponse(responseCode = "400", description = "Faltan datos",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Usuario o contrasena incorrectos",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping("/login")
    public ResponseEntity<AuthResponseDto> login(@Valid @RequestBody LoginRequestDto dto) {
        return ResponseEntity.ok(authService.login(dto));
    }

    //http://localhost:8080/auth/register
    @Operation(summary = "Registrar un usuario",
            description = "Crea un usuario con rol EMPLEADO. La contrasena se guarda cifrada (BCrypt).")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Usuario registrado"),
            @ApiResponse(responseCode = "400", description = "Datos invalidos o usuario ya registrado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping("/register")
    public ResponseEntity<UsuarioResponseDto> registrar(@Valid @RequestBody RegisterRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registrar(dto));
    }
}
