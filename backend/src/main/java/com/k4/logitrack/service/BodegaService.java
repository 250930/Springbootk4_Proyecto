package com.k4.logitrack.service;

import com.k4.logitrack.dto.request.BodegaRequestDto;
import com.k4.logitrack.dto.response.BodegaResponseDto;

import java.util.List;

public interface BodegaService {

    BodegaResponseDto guardar(BodegaRequestDto dto);

    BodegaResponseDto actualizar(BodegaRequestDto dto, Long id);

    List<BodegaResponseDto> listar();

    BodegaResponseDto buscarId(Long id);

    void eliminar(Long id);
}
