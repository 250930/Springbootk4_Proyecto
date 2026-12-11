package com.k4.logitrack.service;

import com.k4.logitrack.dto.request.ProductoRequestDto;
import com.k4.logitrack.dto.response.ProductoResponseDto;

import java.util.List;

public interface ProductoService {

    ProductoResponseDto guardar(ProductoRequestDto dto);

    ProductoResponseDto actualizar(ProductoRequestDto dto, Long id);

    List<ProductoResponseDto> listar();

    ProductoResponseDto buscarId(Long id);

    void eliminar(Long id);

    //Funciones que hacen uso de las consultas del Repository
    List<ProductoResponseDto> filtrarStockBajo(Integer umbral);
}
