package com.k4.logitrack.mapper;

import com.k4.logitrack.dto.response.BodegaResumenResponseDto;
import com.k4.logitrack.dto.response.DetalleMovimientoResponseDto;
import com.k4.logitrack.dto.response.MovimientoResponseDto;
import com.k4.logitrack.model.Bodega;
import com.k4.logitrack.model.DetalleMovimiento;
import com.k4.logitrack.model.Movimiento;
import com.k4.logitrack.model.Producto;
import com.k4.logitrack.model.Usuario;
import com.k4.logitrack.model.enums.TipoMovimiento;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class MovimientoMapper {

    // Crea el movimiento con la fecha actual (usuario y bodegas ya vienen validados del service)
    public Movimiento crearEntidad(TipoMovimiento tipo, Usuario usuario, Bodega origen, Bodega destino) {
        Movimiento m = new Movimiento();
        m.setFecha(LocalDateTime.now());
        m.setTipo(tipo);
        m.setUsuario(usuario);
        m.setBodegaOrigen(origen);
        m.setBodegaDestino(destino);
        return m;
    }

    // Crea un detalle (producto + cantidad)
    public DetalleMovimiento crearDetalle(Producto producto, Integer cantidad) {
        DetalleMovimiento d = new DetalleMovimiento();
        d.setProducto(producto);
        d.setCantidad(cantidad);
        return d;
    }

    // ENTIDAD A DTO (con sub-JSON de bodegas y detalles)
    public MovimientoResponseDto entityToDto(Movimiento m) {
        if (m == null) return null;
        List<DetalleMovimientoResponseDto> detalles = m.getDetalles().stream()
                .map(this::detalleToDto).toList();
        int totalUnidades = m.getDetalles().stream().mapToInt(DetalleMovimiento::getCantidad).sum();
        return new MovimientoResponseDto(m.getId(), m.getFecha(), m.getTipo(), m.getUsuario().getUsername(),
                bodegaResumen(m.getBodegaOrigen()), bodegaResumen(m.getBodegaDestino()),
                detalles, totalUnidades);
    }

    public DetalleMovimientoResponseDto detalleToDto(DetalleMovimiento d) {
        return new DetalleMovimientoResponseDto(d.getId(), d.getProducto().getId(),
                d.getProducto().getNombre(), d.getCantidad());
    }

    private BodegaResumenResponseDto bodegaResumen(Bodega b) {
        return b == null ? null : new BodegaResumenResponseDto(b.getId(), b.getNombre());
    }
}
