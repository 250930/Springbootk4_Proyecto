package com.k4.logitrack.service.impl;

import com.k4.logitrack.dto.request.ProductoRequestDto;
import com.k4.logitrack.dto.response.ProductoResponseDto;
import com.k4.logitrack.exception.BusinessException;
import com.k4.logitrack.exception.ResourceNotFoundException;
import com.k4.logitrack.mapper.ProductoMapper;
import com.k4.logitrack.model.Producto;
import com.k4.logitrack.repository.DetalleMovimientoRepository;
import com.k4.logitrack.repository.InventarioRepository;
import com.k4.logitrack.repository.ProductoRepository;
import com.k4.logitrack.service.ProductoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@RequiredArgsConstructor
@Service
public class ProductoServiceImpl implements ProductoService {
    private final ProductoRepository productoRepository;
    private final ProductoMapper productoMapper;
    private final InventarioRepository inventarioRepository;
    private final DetalleMovimientoRepository detalleMovimientoRepository;

    @Override
    @Transactional
    public ProductoResponseDto guardar(ProductoRequestDto dto) {
        if (productoRepository.existsByNombreIgnoreCase(dto.nombre().trim()))
            throw new BusinessException("Ya existe un producto con el nombre '" + dto.nombre().trim() + "'");
        return productoMapper.entityToDto(productoRepository.save(productoMapper.dtoToEntity(dto)));
    }

    @Override
    @Transactional
    public ProductoResponseDto actualizar(ProductoRequestDto dto, Long id) {
        Producto producto = buscarEntidad(id);
        if (productoRepository.existsByNombreIgnoreCaseAndIdNot(dto.nombre().trim(), id))
            throw new BusinessException("Ya existe otro producto con el nombre '" + dto.nombre().trim() + "'");
        productoMapper.updateEntityFromDto(dto, producto);
        return productoMapper.entityToDto(productoRepository.save(producto));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponseDto> listar() {
        return productoRepository.findAll().stream().map(productoMapper::entityToDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProductoResponseDto buscarId(Long id) {
        return productoMapper.entityToDto(buscarEntidad(id));
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        Producto producto = buscarEntidad(id);
        //No se elimina si tiene movimientos o inventario
        if (detalleMovimientoRepository.existsByProductoId(id))
            throw new BusinessException("No se puede eliminar el producto '" + producto.getNombre()
                    + "' porque tiene movimientos registrados");
        if (inventarioRepository.existsByProductoId(id))
            throw new BusinessException("No se puede eliminar el producto '" + producto.getNombre()
                    + "' porque tiene inventario en bodegas");
        productoRepository.delete(producto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponseDto> filtrarStockBajo(Integer umbral) {
        return productoRepository.findByStockLessThanOrderByStockAsc(umbral).stream()
                .map(productoMapper::entityToDto).toList();
    }

    //Busca el producto o lanza 404
    private Producto buscarEntidad(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", id));
    }
}
