package com.k4.logitrack.service.impl;

import com.k4.logitrack.dto.response.InventarioBodegaResponseDto;
import com.k4.logitrack.dto.response.InventarioResponseDto;
import com.k4.logitrack.exception.ResourceNotFoundException;
import com.k4.logitrack.mapper.InventarioMapper;
import com.k4.logitrack.model.Bodega;
import com.k4.logitrack.repository.BodegaRepository;
import com.k4.logitrack.repository.InventarioRepository;
import com.k4.logitrack.repository.ProductoRepository;
import com.k4.logitrack.service.InventarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

//Solo consultas: el inventario se modifica desde MovimientoServiceImpl
@RequiredArgsConstructor
@Service
@Transactional(readOnly = true)
public class InventarioServiceImpl implements InventarioService {
    private final InventarioRepository inventarioRepository;
    private final BodegaRepository bodegaRepository;
    private final ProductoRepository productoRepository;
    private final InventarioMapper inventarioMapper;

    @Override
    public List<InventarioResponseDto> listar() {
        return inventarioRepository.findAllByOrderByBodegaNombreAscProductoNombreAsc().stream()
                .map(inventarioMapper::entityToDto).toList();
    }

    @Override
    public InventarioBodegaResponseDto listarPorBodega(Long bodegaId) {
        Bodega bodega = bodegaRepository.findById(bodegaId)
                .orElseThrow(() -> new ResourceNotFoundException("Bodega", bodegaId));
        List<InventarioResponseDto> productos = inventarioRepository.findByBodegaIdOrderByProductoNombreAsc(bodegaId)
                .stream().map(inventarioMapper::entityToDto).toList();
        long ocupadas = inventarioRepository.sumarCantidadPorBodega(bodegaId);
        return new InventarioBodegaResponseDto(bodega.getId(), bodega.getNombre(), bodega.getCapacidad(),
                ocupadas, bodega.getCapacidad() - ocupadas, productos);
    }

    @Override
    public List<InventarioResponseDto> listarPorProducto(Long productoId) {
        if (!productoRepository.existsById(productoId))
            throw new ResourceNotFoundException("Producto", productoId);
        return inventarioRepository.findByProductoIdOrderByBodegaNombreAsc(productoId).stream()
                .map(inventarioMapper::entityToDto).toList();
    }
}
