package com.k4.logitrack.repository;

import com.k4.logitrack.dto.response.ProductoMovidoResponseDto;
import com.k4.logitrack.model.DetalleMovimiento;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DetalleMovimientoRepository extends JpaRepository<DetalleMovimiento, Long> {

    //Para no eliminar un producto que aparece en movimientos
    boolean existsByProductoId(Long productoId);

    //Reporte: productos mas movidos. El Pageable limita al top pedido
    @Query("""
            SELECT new com.k4.logitrack.dto.response.ProductoMovidoResponseDto(
                p.id, p.nombre, SUM(d.cantidad), COUNT(d.id))
            FROM DetalleMovimiento d JOIN d.producto p
            GROUP BY p.id, p.nombre
            ORDER BY SUM(d.cantidad) DESC, p.nombre ASC
            """)
    List<ProductoMovidoResponseDto> reporteProductosMasMovidos(Pageable pageable);
}
