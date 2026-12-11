package com.k4.logitrack.service;

import com.k4.logitrack.dto.response.ReporteResumenResponseDto;

public interface ReporteService {

    ReporteResumenResponseDto generarResumen(Integer top);
}
