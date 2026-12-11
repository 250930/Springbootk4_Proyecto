package com.k4.logitrack.service.impl;

import com.k4.logitrack.dto.request.DetalleMovimientoRequestDto;
import com.k4.logitrack.dto.request.MovimientoRequestDto;
import com.k4.logitrack.dto.response.MovimientoResponseDto;
import com.k4.logitrack.exception.BusinessException;
import com.k4.logitrack.exception.ResourceNotFoundException;
import com.k4.logitrack.exception.UnauthorizedException;
import com.k4.logitrack.mapper.InventarioMapper;
import com.k4.logitrack.mapper.MovimientoMapper;
import com.k4.logitrack.model.Bodega;
import com.k4.logitrack.model.Inventario;
import com.k4.logitrack.model.Movimiento;
import com.k4.logitrack.model.Producto;
import com.k4.logitrack.model.Usuario;
import com.k4.logitrack.model.enums.TipoMovimiento;
import com.k4.logitrack.repository.BodegaRepository;
import com.k4.logitrack.repository.InventarioRepository;
import com.k4.logitrack.repository.MovimientoRepository;
import com.k4.logitrack.repository.ProductoRepository;
import com.k4.logitrack.repository.UsuarioRepository;
import com.k4.logitrack.security.SecurityUtils;
import com.k4.logitrack.service.MovimientoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/*
 * ENTRADA suma, SALIDA resta y TRANSFERENCIA pasa de una bodega a otra.
 * Se valida el stock del origen y la capacidad del destino.
 * Todo va en una transaccion: si algo falla no se guarda nada.
 */
@RequiredArgsConstructor
@Service
public class MovimientoServiceImpl implements MovimientoService {
    private final MovimientoRepository movimientoRepository;
    private final BodegaRepository bodegaRepository;
    private final ProductoRepository productoRepository;
    private final InventarioRepository inventarioRepository;
    private final UsuarioRepository usuarioRepository;
    private final MovimientoMapper movimientoMapper;
    private final InventarioMapper inventarioMapper;

    @Override
    @Transactional
    public MovimientoResponseDto guardar(MovimientoRequestDto dto) {
        TipoMovimiento tipo = dto.tipo();

        //1. Validar bodegas y productos
        validarBodegasSegunTipo(dto);
        validarProductosNoRepetidos(dto.detalles());

        //2. El responsable es el usuario del token
        String username = SecurityUtils.usernameActual();
        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new UnauthorizedException("El usuario del token no existe. Inicia sesion nuevamente"));

        //3. Bloquear las bodegas, siempre en orden de id para que dos movimientos no se traben
        Bodega origen = null;
        Bodega destino = null;
        if (dto.bodegaOrigenId() != null && dto.bodegaDestinoId() != null
                && dto.bodegaDestinoId() < dto.bodegaOrigenId()) {
            destino = buscarBodegaBloqueada(dto.bodegaDestinoId());
            origen = buscarBodegaBloqueada(dto.bodegaOrigenId());
        } else {
            if (dto.bodegaOrigenId() != null) origen = buscarBodegaBloqueada(dto.bodegaOrigenId());
            if (dto.bodegaDestinoId() != null) destino = buscarBodegaBloqueada(dto.bodegaDestinoId());
        }

        //4. Que quepa en la bodega destino
        if (destino != null) {
            long totalUnidades = dto.detalles().stream().mapToLong(DetalleMovimientoRequestDto::cantidad).sum();
            long ocupadas = inventarioRepository.sumarCantidadPorBodega(destino.getId());
            if (ocupadas + totalUnidades > destino.getCapacidad()) {
                throw new BusinessException("La bodega '" + destino.getNombre() + "' no tiene capacidad suficiente: "
                        + "capacidad " + destino.getCapacidad() + ", ocupadas " + ocupadas
                        + ", disponibles " + (destino.getCapacidad() - ocupadas)
                        + ", se intentan ingresar " + totalUnidades);
            }
        }

        //5. Armar el movimiento y actualizar el inventario producto por producto
        Movimiento movimiento = movimientoMapper.crearEntidad(tipo, usuario, origen, destino);
        List<DetalleMovimientoRequestDto> detallesOrdenados = dto.detalles().stream()
                .sorted(Comparator.comparing(DetalleMovimientoRequestDto::productoId)).toList();

        for (DetalleMovimientoRequestDto detalle : detallesOrdenados) {
            Producto producto = productoRepository.buscarParaActualizar(detalle.productoId())
                    .orElseThrow(() -> new ResourceNotFoundException("Producto", detalle.productoId()));
            int cantidad = detalle.cantidad();

            if (origen != null) descontarDeBodega(origen, producto, cantidad);
            if (destino != null) sumarABodega(destino, producto, cantidad);

            //El stock total del producto solo cambia en ENTRADA y SALIDA
            if (tipo == TipoMovimiento.ENTRADA) producto.setStock(producto.getStock() + cantidad);
            if (tipo == TipoMovimiento.SALIDA) producto.setStock(producto.getStock() - cantidad);
            productoRepository.save(producto);

            movimiento.agregarDetalle(movimientoMapper.crearDetalle(producto, cantidad));
        }

        //6. Guardar el movimiento con sus detalles
        return movimientoMapper.entityToDto(movimientoRepository.save(movimiento));
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovimientoResponseDto> listar() {
        return movimientoRepository.findAllByOrderByFechaDesc().stream()
                .map(movimientoMapper::entityToDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MovimientoResponseDto buscarId(Long id) {
        Movimiento movimiento = movimientoRepository.findWithDetallesById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movimiento", id));
        return movimientoMapper.entityToDto(movimiento);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovimientoResponseDto> filtrarPorRangoFechas(LocalDate inicio, LocalDate fin) {
        if (inicio.isAfter(fin))
            throw new BusinessException("La fecha de inicio no puede ser posterior a la fecha fin");
        //Se incluye el dia completo: desde las 00:00 de inicio hasta las 23:59:59.999999 de fin
        LocalDateTime desde = inicio.atStartOfDay();
        LocalDateTime hasta = fin.atTime(23, 59, 59, 999_999_000);
        return movimientoRepository.findByFechaBetweenOrderByFechaAsc(desde, hasta)
                .stream().map(movimientoMapper::entityToDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovimientoResponseDto> filtrarPorTipo(TipoMovimiento tipo) {
        return movimientoRepository.findByTipoOrderByFechaDesc(tipo).stream()
                .map(movimientoMapper::entityToDto).toList();
    }

    // ----- Metodos de apoyo -----

    private void validarBodegasSegunTipo(MovimientoRequestDto dto) {
        Long origen = dto.bodegaOrigenId();
        Long destino = dto.bodegaDestinoId();
        switch (dto.tipo()) {
            case ENTRADA -> {
                if (destino == null) throw new BusinessException("Una ENTRADA requiere la bodega destino");
                if (origen != null) throw new BusinessException("Una ENTRADA no lleva bodega origen");
            }
            case SALIDA -> {
                if (origen == null) throw new BusinessException("Una SALIDA requiere la bodega origen");
                if (destino != null) throw new BusinessException("Una SALIDA no lleva bodega destino");
            }
            case TRANSFERENCIA -> {
                if (origen == null || destino == null)
                    throw new BusinessException("Una TRANSFERENCIA requiere bodega origen y bodega destino");
                if (origen.equals(destino))
                    throw new BusinessException("La bodega origen y la bodega destino deben ser distintas");
            }
        }
    }

    private void validarProductosNoRepetidos(List<DetalleMovimientoRequestDto> detalles) {
        Set<Long> ids = new HashSet<>();
        for (DetalleMovimientoRequestDto d : detalles) {
            if (!ids.add(d.productoId()))
                throw new BusinessException("El producto con id " + d.productoId()
                        + " esta repetido en el movimiento; suma las cantidades en un solo detalle");
        }
    }

    private Bodega buscarBodegaBloqueada(Long id) {
        return bodegaRepository.buscarParaActualizar(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bodega", id));
    }

    //Resta del inventario del origen si hay stock suficiente
    private void descontarDeBodega(Bodega bodega, Producto producto, int cantidad) {
        Inventario inventario = inventarioRepository.buscarParaActualizar(bodega.getId(), producto.getId())
                .orElse(null);
        int disponible = inventario == null ? 0 : inventario.getCantidad();
        if (disponible < cantidad) {
            throw new BusinessException("Stock insuficiente de '" + producto.getNombre() + "' en la bodega '"
                    + bodega.getNombre() + "': disponible " + disponible + ", solicitado " + cantidad);
        }
        inventario.setCantidad(disponible - cantidad);
        inventarioRepository.save(inventario);
    }

    //Suma al inventario del destino (si el producto no estaba ahi, se crea)
    private void sumarABodega(Bodega bodega, Producto producto, int cantidad) {
        Inventario inventario = inventarioRepository.buscarParaActualizar(bodega.getId(), producto.getId())
                .orElseGet(() -> inventarioMapper.crearEntidad(bodega, producto));
        inventario.setCantidad(inventario.getCantidad() + cantidad);
        inventarioRepository.save(inventario);
    }
}
