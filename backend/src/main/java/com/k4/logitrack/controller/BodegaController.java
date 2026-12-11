package com.k4.logitrack.controller;

import com.k4.logitrack.dto.request.BodegaRequestDto;
import com.k4.logitrack.dto.response.BodegaResponseDto;
import com.k4.logitrack.exception.ErrorResponse;
import com.k4.logitrack.service.BodegaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

//Consultar: ADMIN y EMPLEADO. Crear, actualizar y eliminar: solo ADMIN
@Tag(name = "Bodegas", description = "Registrar, consultar, actualizar y eliminar bodegas")
@RestController
//http://localhost:8080/bodegas
@RequestMapping("/bodegas")
@RequiredArgsConstructor
public class BodegaController {
    private final BodegaService bodegaService;

    @Operation(summary = "Crear una bodega", description = "Solo ADMIN. El nombre no se puede repetir.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Bodega creada correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos invalidos o nombre repetido",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Sin token o token invalido",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "El rol no tiene permiso",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<BodegaResponseDto> crear(@Valid @RequestBody BodegaRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bodegaService.guardar(dto));
    }

    @Operation(summary = "Listar todas las bodegas")
    @ApiResponse(responseCode = "200", description = "Listado de bodegas")
    @GetMapping
    public ResponseEntity<List<BodegaResponseDto>> listar() {
        return ResponseEntity.ok(bodegaService.listar());
    }

    //http://localhost:8080/bodegas/1
    @Operation(summary = "Buscar una bodega por id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Bodega encontrada"),
            @ApiResponse(responseCode = "404", description = "La bodega no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<BodegaResponseDto> buscarId(@PathVariable Long id) {
        return ResponseEntity.ok(bodegaService.buscarId(id));
    }

    @Operation(summary = "Actualizar una bodega", description = "Solo ADMIN.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Bodega actualizada"),
            @ApiResponse(responseCode = "400", description = "Datos invalidos o nombre repetido",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "La bodega no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<BodegaResponseDto> actualizar(@Valid @RequestBody BodegaRequestDto dto,
                                                        @PathVariable Long id) {
        return ResponseEntity.ok(bodegaService.actualizar(dto, id));
    }

    @Operation(summary = "Eliminar una bodega",
            description = "Solo ADMIN. No se puede eliminar si tiene inventario o movimientos.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Bodega eliminada"),
            @ApiResponse(responseCode = "400", description = "La bodega tiene inventario o movimientos",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "La bodega no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        bodegaService.eliminar(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
