package com.k4.logitrack.controller;

import com.k4.logitrack.dto.response.InventarioBodegaResponseDto;
import com.k4.logitrack.dto.response.InventarioResponseDto;
import com.k4.logitrack.exception.ErrorResponse;
import com.k4.logitrack.service.InventarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

//Solo consulta: el inventario cambia unicamente con los movimientos
@Tag(name = "Inventario", description = "Stock de cada producto en cada bodega")
@RestController
//http://localhost:8080/inventario
@RequestMapping("/inventario")
@RequiredArgsConstructor
public class InventarioController {
    private final InventarioService inventarioService;

    @Operation(summary = "Listar todo el inventario", description = "Stock de cada producto en cada bodega.")
    @ApiResponse(responseCode = "200", description = "Inventario completo")
    @GetMapping
    public ResponseEntity<List<InventarioResponseDto>> listar() {
        return ResponseEntity.ok(inventarioService.listar());
    }

    //http://localhost:8080/inventario/bodega/1
    @Operation(summary = "Inventario de una bodega",
            description = "Productos de la bodega con su capacidad, unidades ocupadas y disponibles.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Inventario de la bodega"),
            @ApiResponse(responseCode = "404", description = "La bodega no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/bodega/{id}")
    public ResponseEntity<InventarioBodegaResponseDto> porBodega(@PathVariable Long id) {
        return ResponseEntity.ok(inventarioService.listarPorBodega(id));
    }

    //http://localhost:8080/inventario/producto/1
    @Operation(summary = "Bodegas donde esta un producto", description = "Stock del producto en cada bodega.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Stock del producto por bodega"),
            @ApiResponse(responseCode = "404", description = "El producto no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/producto/{id}")
    public ResponseEntity<List<InventarioResponseDto>> porProducto(@PathVariable Long id) {
        return ResponseEntity.ok(inventarioService.listarPorProducto(id));
    }
}
