package com.k4.logitrack.service.impl;

import com.k4.logitrack.dto.response.ProductoMovidoResponseDto;
import com.k4.logitrack.dto.response.ReporteResumenResponseDto;
import com.k4.logitrack.dto.response.StockBodegaResponseDto;
import com.k4.logitrack.repository.BodegaRepository;
import com.k4.logitrack.repository.DetalleMovimientoRepository;
import com.k4.logitrack.repository.InventarioRepository;
import com.k4.logitrack.repository.MovimientoRepository;
import com.k4.logitrack.repository.ProductoRepository;
import com.k4.logitrack.service.ReporteService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

//Los totales los calcula la BD con SUM, COUNT y GROUP BY
@RequiredArgsConstructor
@Service
@Transactional(readOnly = true)
public class ReporteServiceImpl implements ReporteService {
    private final BodegaRepository bodegaRepository;
    private final ProductoRepository productoRepository;
    private final InventarioRepository inventarioRepository;
    private final MovimientoRepository movimientoRepository;
    private final DetalleMovimientoRepository detalleMovimientoRepository;

    @Override
    public ReporteResumenResponseDto generarResumen(Integer top) {
        List<StockBodegaResponseDto> stockPorBodega = bodegaRepository.reporteStockPorBodega();
        List<ProductoMovidoResponseDto> masMovidos =
                detalleMovimientoRepository.reporteProductosMasMovidos(PageRequest.of(0, top));

        return new ReporteResumenResponseDto(
                LocalDateTime.now(),
                bodegaRepository.count(),
                productoRepository.count(),
                inventarioRepository.sumarCantidadTotal(),
                movimientoRepository.count(),
                stockPorBodega,
                masMovidos
        );
    }
}
