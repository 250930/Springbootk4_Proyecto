package com.k4.logitrack.repository;

import com.k4.logitrack.dto.response.StockBodegaResponseDto;
import com.k4.logitrack.model.Bodega;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

//                                         Entidad a consultar, Tipo de dato de la llave primaria.
@Repository
public interface BodegaRepository extends JpaRepository<Bodega, Long> {

    //Para no repetir el nombre al crear
    boolean existsByNombreIgnoreCase(String nombre);

    //Para no repetir el nombre al actualizar (ignorando la misma bodega)
    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);

    //Bloquea la fila mientras se registra un movimiento, para que dos al tiempo no pasen la capacidad
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM Bodega b WHERE b.id = :id")
    Optional<Bodega> buscarParaActualizar(@Param("id") Long id);

    //Reporte: stock total por bodega. LEFT JOIN para que salgan tambien las bodegas vacias
    @Query("""
            SELECT new com.k4.logitrack.dto.response.StockBodegaResponseDto(
                b.id, b.nombre, b.capacidad, COALESCE(SUM(i.cantidad), 0L))
            FROM Bodega b LEFT JOIN Inventario i ON i.bodega = b
            GROUP BY b.id, b.nombre, b.capacidad
            ORDER BY COALESCE(SUM(i.cantidad), 0L) DESC, b.nombre ASC
            """)
    List<StockBodegaResponseDto> reporteStockPorBodega();
}
