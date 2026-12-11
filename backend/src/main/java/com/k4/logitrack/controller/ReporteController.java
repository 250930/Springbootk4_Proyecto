package com.k4.logitrack.controller;

import com.k4.logitrack.dto.response.ReporteResumenResponseDto;
import com.k4.logitrack.exception.ErrorResponse;
import com.k4.logitrack.service.ReporteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Reportes", description = "Resumen general: stock por bodega y productos mas movidos (solo ADMIN)")
@RestController
//http://localhost:8080/reportes
@RequestMapping("/reportes")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class ReporteController {
    private final ReporteService reporteService;

    //http://localhost:8080/reportes/resumen?top=5
    @Operation(summary = "Reporte de resumen",
            description = "Totales generales, stock total por bodega (con % de ocupacion) "
                    + "y los productos mas movidos en todos los movimientos.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Reporte generado"),
            @ApiResponse(responseCode = "400", description = "El parametro top no esta entre 1 y 50",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Sin token o token invalido",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "El usuario no es ADMIN",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/resumen")
    public ResponseEntity<ReporteResumenResponseDto> resumen(
            @Parameter(description = "Cantidad de productos mas movidos a mostrar (1 a 50)", example = "5")
            @RequestParam(defaultValue = "5")
            @Min(value = 1, message = "top debe ser mayor a 0")
            @Max(value = 50, message = "top no puede ser mayor a 50") Integer top) {
        return ResponseEntity.ok(reporteService.generarResumen(top));
    }
}
