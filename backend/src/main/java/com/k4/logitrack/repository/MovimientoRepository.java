package com.k4.logitrack.repository;

import com.k4.logitrack.model.Movimiento;
import com.k4.logitrack.model.enums.TipoMovimiento;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

//@EntityGraph trae usuario, bodegas y detalles en una sola consulta
@Repository
public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {

    @EntityGraph(attributePaths = {"usuario", "bodegaOrigen", "bodegaDestino", "detalles", "detalles.producto"})
    List<Movimiento> findAllByOrderByFechaDesc();

    @EntityGraph(attributePaths = {"usuario", "bodegaOrigen", "bodegaDestino", "detalles", "detalles.producto"})
    Optional<Movimiento> findWithDetallesById(Long id);

    //Movimientos por rango de fechas: WHERE fecha BETWEEN :inicio AND :fin
    @EntityGraph(attributePaths = {"usuario", "bodegaOrigen", "bodegaDestino", "detalles", "detalles.producto"})
    List<Movimiento> findByFechaBetweenOrderByFechaAsc(LocalDateTime inicio, LocalDateTime fin);

    //Movimientos por tipo (ENTRADA, SALIDA, TRANSFERENCIA)
    @EntityGraph(attributePaths = {"usuario", "bodegaOrigen", "bodegaDestino", "detalles", "detalles.producto"})
    List<Movimiento> findByTipoOrderByFechaDesc(TipoMovimiento tipo);

    //Para no eliminar una bodega que tiene movimientos
    boolean existsByBodegaOrigenIdOrBodegaDestinoId(Long bodegaOrigenId, Long bodegaDestinoId);
}
