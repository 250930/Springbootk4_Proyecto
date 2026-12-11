package com.k4.logitrack.service.impl;

import com.k4.logitrack.dto.response.AuditoriaResponseDto;
import com.k4.logitrack.exception.ResourceNotFoundException;
import com.k4.logitrack.mapper.AuditoriaMapper;
import com.k4.logitrack.model.Auditoria;
import com.k4.logitrack.model.enums.TipoOperacion;
import com.k4.logitrack.repository.AuditoriaRepository;
import com.k4.logitrack.service.AuditoriaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

//Consultas de auditoria (solo lectura)
@RequiredArgsConstructor
@Service
@Transactional(readOnly = true)
public class AuditoriaServiceImpl implements AuditoriaService {
    private final AuditoriaRepository auditoriaRepository;
    private final AuditoriaMapper auditoriaMapper;

    @Override
    public List<AuditoriaResponseDto> listar() {
        return aDto(auditoriaRepository.findAllByOrderByFechaHoraDesc());
    }

    @Override
    public AuditoriaResponseDto buscarId(Long id) {
        Auditoria auditoria = auditoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Auditoria", id));
        return auditoriaMapper.entityToDto(auditoria);
    }

    @Override
    public List<AuditoriaResponseDto> filtrarPorUsuario(String usuario) {
        return aDto(auditoriaRepository.findByUsuarioIgnoreCaseOrderByFechaHoraDesc(usuario.trim()));
    }

    @Override
    public List<AuditoriaResponseDto> filtrarPorTipoOperacion(TipoOperacion tipo) {
        return aDto(auditoriaRepository.findByTipoOperacionOrderByFechaHoraDesc(tipo));
    }

    @Override
    public List<AuditoriaResponseDto> filtrarPorEntidad(String entidad, Long entidadId) {
        List<Auditoria> resultado = entidadId == null
                ? auditoriaRepository.findByEntidadIgnoreCaseOrderByFechaHoraDesc(entidad.trim())
                : auditoriaRepository.findByEntidadIgnoreCaseAndEntidadIdOrderByFechaHoraDesc(entidad.trim(), entidadId);
        return aDto(resultado);
    }

    private List<AuditoriaResponseDto> aDto(List<Auditoria> auditorias) {
        return auditorias.stream().map(auditoriaMapper::entityToDto).toList();
    }
}
