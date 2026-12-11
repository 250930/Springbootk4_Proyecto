package com.k4.logitrack.repository;

import com.k4.logitrack.model.Inventario;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InventarioRepository extends JpaRepository<Inventario, Long> {

    //Bloquea la fila (FOR UPDATE) para que dos movimientos al tiempo no descuenten el mismo stock
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT i FROM Inventario i WHERE i.bodega.id = :bodegaId AND i.producto.id = :productoId")
    Optional<Inventario> buscarParaActualizar(@Param("bodegaId") Long bodegaId,
                                              @Param("productoId") Long productoId);

    //Unidades ocupadas en una bodega (para validar la capacidad)
    @Query("SELECT COALESCE(SUM(i.cantidad), 0L) FROM Inventario i WHERE i.bodega.id = :bodegaId")
    Long sumarCantidadPorBodega(@Param("bodegaId") Long bodegaId);

    //Reporte: unidades totales guardadas en todas las bodegas
    @Query("SELECT COALESCE(SUM(i.cantidad), 0L) FROM Inventario i")
    Long sumarCantidadTotal();

    //@EntityGraph trae bodega y producto en la misma consulta
    @EntityGraph(attributePaths = {"bodega", "producto"})
    List<Inventario> findAllByOrderByBodegaNombreAscProductoNombreAsc();

    //Inventario de una bodega
    @EntityGraph(attributePaths = {"bodega", "producto"})
    List<Inventario> findByBodegaIdOrderByProductoNombreAsc(Long bodegaId);

    //En que bodegas esta un producto
    @EntityGraph(attributePaths = {"bodega", "producto"})
    List<Inventario> findByProductoIdOrderByBodegaNombreAsc(Long productoId);

    //Para no eliminar bodegas / productos que tienen inventario
    boolean existsByBodegaId(Long bodegaId);

    boolean existsByProductoId(Long productoId);
}
