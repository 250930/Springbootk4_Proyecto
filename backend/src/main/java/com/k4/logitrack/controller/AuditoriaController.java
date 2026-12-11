package com.k4.logitrack.controller;

import com.k4.logitrack.dto.response.AuditoriaResponseDto;
import com.k4.logitrack.exception.ErrorResponse;
import com.k4.logitrack.model.enums.TipoOperacion;
import com.k4.logitrack.service.AuditoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

//Consulta de auditorias (solo ADMIN). Los registros los crea solo el AuditoriaListener
@Tag(name = "Auditorias", description = "Historial automatico de cambios (INSERT, UPDATE, DELETE). Solo ADMIN")
@RestController
//http://localhost:8080/auditorias
@RequestMapping("/auditorias")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AuditoriaController {
    private final AuditoriaService auditoriaService;

    @Operation(summary = "Listar auditorias", description = "De la mas reciente a la mas antigua.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado de auditorias"),
            @ApiResponse(responseCode = "403", description = "Solo ADMIN",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping
    public ResponseEntity<List<AuditoriaResponseDto>> listar() {
        return ResponseEntity.ok(auditoriaService.listar());
    }

    //http://localhost:8080/auditorias/usuario/admin
    @Operation(summary = "Auditorias por usuario", description = "Cambios realizados por un usuario (username).")
    @ApiResponse(responseCode = "200", description = "Auditorias del usuario")
    @GetMapping("/usuario/{username}")
    public ResponseEntity<List<AuditoriaResponseDto>> porUsuario(
            @Parameter(description = "Username", example = "admin") @PathVariable String username) {
        return ResponseEntity.ok(auditoriaService.filtrarPorUsuario(username));
    }

    //http://localhost:8080/auditorias/operacion/UPDATE
    @Operation(summary = "Auditorias por tipo de operacion", description = "INSERT, UPDATE o DELETE.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Auditorias del tipo indicado"),
            @ApiResponse(responseCode = "400", description = "Tipo de operacion invalido",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/operacion/{tipo}")
    public ResponseEntity<List<AuditoriaResponseDto>> porTipoOperacion(@PathVariable TipoOperacion tipo) {
        return ResponseEntity.ok(auditoriaService.filtrarPorTipoOperacion(tipo));
    }

    //http://localhost:8080/auditorias/entidad/Producto?entidadId=3
    @Operation(summary = "Historial de una entidad",
            description = "Cambios de una entidad (Bodega, Producto, Inventario, Movimiento, Usuario). "
                    + "Con entidadId se filtra un registro puntual.")
    @ApiResponse(responseCode = "200", description = "Historial de la entidad")
    @GetMapping("/entidad/{entidad}")
    public ResponseEntity<List<AuditoriaResponseDto>> porEntidad(
            @Parameter(description = "Nombre de la entidad", example = "Producto") @PathVariable String entidad,
            @Parameter(description = "Id del registro (opcional)", example = "3")
            @RequestParam(required = false) Long entidadId) {
        return ResponseEntity.ok(auditoriaService.filtrarPorEntidad(entidad, entidadId));
    }

    //http://localhost:8080/auditorias/1
    @Operation(summary = "Buscar una auditoria por id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Auditoria encontrada"),
            @ApiResponse(responseCode = "404", description = "La auditoria no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<AuditoriaResponseDto> buscarId(@PathVariable Long id) {
        return ResponseEntity.ok(auditoriaService.buscarId(id));
    }
}
