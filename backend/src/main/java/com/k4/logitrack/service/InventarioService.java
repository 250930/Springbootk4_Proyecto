package com.k4.logitrack.service;

import com.k4.logitrack.dto.response.InventarioBodegaResponseDto;
import com.k4.logitrack.dto.response.InventarioResponseDto;

import java.util.List;

public interface InventarioService {

    List<InventarioResponseDto> listar();

    InventarioBodegaResponseDto listarPorBodega(Long bodegaId);

    List<InventarioResponseDto> listarPorProducto(Long productoId);
}
