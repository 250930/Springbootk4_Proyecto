package com.k4.logitrack.service;

import com.k4.logitrack.dto.request.MovimientoRequestDto;
import com.k4.logitrack.dto.response.MovimientoResponseDto;
import com.k4.logitrack.model.enums.TipoMovimiento;

import java.time.LocalDate;
import java.util.List;

public interface MovimientoService {

    MovimientoResponseDto guardar(MovimientoRequestDto dto);

    List<MovimientoResponseDto> listar();

    MovimientoResponseDto buscarId(Long id);

    //Funciones que hacen uso de las consultas del Repository
    List<MovimientoResponseDto> filtrarPorRangoFechas(LocalDate inicio, LocalDate fin);

    List<MovimientoResponseDto> filtrarPorTipo(TipoMovimiento tipo);
}
