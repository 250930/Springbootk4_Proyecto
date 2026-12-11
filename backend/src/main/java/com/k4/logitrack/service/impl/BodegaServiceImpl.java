package com.k4.logitrack.service.impl;

import com.k4.logitrack.dto.request.BodegaRequestDto;
import com.k4.logitrack.dto.response.BodegaResponseDto;
import com.k4.logitrack.exception.BusinessException;
import com.k4.logitrack.exception.ResourceNotFoundException;
import com.k4.logitrack.mapper.BodegaMapper;
import com.k4.logitrack.model.Bodega;
import com.k4.logitrack.repository.BodegaRepository;
import com.k4.logitrack.repository.InventarioRepository;
import com.k4.logitrack.repository.MovimientoRepository;
import com.k4.logitrack.service.BodegaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@RequiredArgsConstructor
@Service
public class BodegaServiceImpl implements BodegaService {
    private final BodegaRepository bodegaRepository;
    private final BodegaMapper bodegaMapper;
    private final InventarioRepository inventarioRepository;
    private final MovimientoRepository movimientoRepository;

    @Override
    @Transactional
    public BodegaResponseDto guardar(BodegaRequestDto dto) {
        if (bodegaRepository.existsByNombreIgnoreCase(dto.nombre().trim()))
            throw new BusinessException("Ya existe una bodega con el nombre '" + dto.nombre().trim() + "'");
        return bodegaMapper.entityToDto(bodegaRepository.save(bodegaMapper.dtoToEntity(dto)));
    }

    @Override
    @Transactional
    public BodegaResponseDto actualizar(BodegaRequestDto dto, Long id) {
        Bodega bodega = buscarEntidad(id);
        if (bodegaRepository.existsByNombreIgnoreCaseAndIdNot(dto.nombre().trim(), id))
            throw new BusinessException("Ya existe otra bodega con el nombre '" + dto.nombre().trim() + "'");
        //La capacidad no puede quedar por debajo de lo que ya hay guardado
        long ocupadas = inventarioRepository.sumarCantidadPorBodega(id);
        if (dto.capacidad() < ocupadas)
            throw new BusinessException("La capacidad no puede ser menor a las unidades almacenadas actualmente ("
                    + ocupadas + ")");
        bodegaMapper.updateEntityFromDto(dto, bodega);
        return bodegaMapper.entityToDto(bodegaRepository.save(bodega));
    }

    @Override
    @Transactional(readOnly = true)
    public List<BodegaResponseDto> listar() {
        return bodegaRepository.findAll().stream().map(bodegaMapper::entityToDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public BodegaResponseDto buscarId(Long id) {
        return bodegaMapper.entityToDto(buscarEntidad(id));
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        Bodega bodega = buscarEntidad(id);
        //No se elimina si tiene movimientos o inventario
        if (movimientoRepository.existsByBodegaOrigenIdOrBodegaDestinoId(id, id))
            throw new BusinessException("No se puede eliminar la bodega '" + bodega.getNombre()
                    + "' porque tiene movimientos registrados");
        if (inventarioRepository.existsByBodegaId(id))
            throw new BusinessException("No se puede eliminar la bodega '" + bodega.getNombre()
                    + "' porque tiene inventario");
        bodegaRepository.delete(bodega);
    }

    //Busca la bodega o lanza 404
    private Bodega buscarEntidad(Long id) {
        return bodegaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bodega", id));
    }
}
