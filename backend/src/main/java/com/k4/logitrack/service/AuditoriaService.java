package com.k4.logitrack.service;

import com.k4.logitrack.dto.response.AuditoriaResponseDto;
import com.k4.logitrack.model.enums.TipoOperacion;

import java.util.List;

public interface AuditoriaService {

    List<AuditoriaResponseDto> listar();

    AuditoriaResponseDto buscarId(Long id);

    //Funciones que hacen uso de las consultas del Repository
    List<AuditoriaResponseDto> filtrarPorUsuario(String usuario);

    List<AuditoriaResponseDto> filtrarPorTipoOperacion(TipoOperacion tipo);

    List<AuditoriaResponseDto> filtrarPorEntidad(String entidad, Long entidadId);
}
