package com.k4.logitrack.controller;

import com.k4.logitrack.dto.request.MovimientoRequestDto;
import com.k4.logitrack.dto.response.MovimientoResponseDto;
import com.k4.logitrack.exception.ErrorResponse;
import com.k4.logitrack.model.enums.TipoMovimiento;
import com.k4.logitrack.service.MovimientoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

//Los movimientos no se editan ni se eliminan: para corregir se registra el movimiento contrario
@Tag(name = "Movimientos", description = "Entradas, salidas y transferencias entre bodegas")
@RestController
//http://localhost:8080/movimientos
@RequestMapping("/movimientos")
@RequiredArgsConstructor
public class MovimientoController {
    private final MovimientoService movimientoService;

    @Operation(summary = "Registrar un movimiento",
            description = """
                    Registra una ENTRADA (solo bodegaDestinoId), una SALIDA (solo bodegaOrigenId) \
                    o una TRANSFERENCIA (ambas bodegas, distintas). \
                    La fecha y el usuario responsable los asigna el sistema (usuario del token). \
                    Actualiza el inventario de las bodegas y el stock de los productos.""")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Movimiento registrado"),
            @ApiResponse(responseCode = "400",
                    description = "Datos invalidos, stock insuficiente, capacidad superada o bodegas incorrectas",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Sin token o token invalido",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Bodega o producto no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping
    public ResponseEntity<MovimientoResponseDto> crear(@Valid @RequestBody MovimientoRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(movimientoService.guardar(dto));
    }

    @Operation(summary = "Listar movimientos", description = "Del mas reciente al mas antiguo.")
    @ApiResponse(responseCode = "200", description = "Listado de movimientos")
    @GetMapping
    public ResponseEntity<List<MovimientoResponseDto>> listar() {
        return ResponseEntity.ok(movimientoService.listar());
    }

    //http://localhost:8080/movimientos/rango?inicio=2026-11-01&fin=2026-11-30
    @Operation(summary = "Movimientos por rango de fechas",
            description = "Movimientos con fecha BETWEEN inicio y fin (ambos dias incluidos). Formato: yyyy-MM-dd.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Movimientos del rango"),
            @ApiResponse(responseCode = "400", description = "Fechas invalidas o inicio posterior a fin",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/rango")
    public ResponseEntity<List<MovimientoResponseDto>> porRangoFechas(
            @Parameter(description = "Fecha inicial (yyyy-MM-dd)", example = "2026-11-01")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @Parameter(description = "Fecha final (yyyy-MM-dd)", example = "2026-11-30")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return ResponseEntity.ok(movimientoService.filtrarPorRangoFechas(inicio, fin));
    }

    //http://localhost:8080/movimientos/tipo/ENTRADA
    @Operation(summary = "Movimientos por tipo", description = "ENTRADA, SALIDA o TRANSFERENCIA.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Movimientos del tipo indicado"),
            @ApiResponse(responseCode = "400", description = "Tipo invalido",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/tipo/{tipo}")
    public ResponseEntity<List<MovimientoResponseDto>> porTipo(@PathVariable TipoMovimiento tipo) {
        return ResponseEntity.ok(movimientoService.filtrarPorTipo(tipo));
    }

    //http://localhost:8080/movimientos/1
    @Operation(summary = "Buscar un movimiento por id", description = "Incluye sus productos y cantidades.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Movimiento encontrado"),
            @ApiResponse(responseCode = "404", description = "El movimiento no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<MovimientoResponseDto> buscarId(@PathVariable Long id) {
        return ResponseEntity.ok(movimientoService.buscarId(id));
    }
}
