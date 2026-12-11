package com.k4.logitrack.repository;

import com.k4.logitrack.model.Producto;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

//                                           Entidad a consultar, Tipo de dato de la llave primaria.
@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {

    //Para no repetir el nombre al crear
    boolean existsByNombreIgnoreCase(String nombre);

    //Para no repetir el nombre al actualizar (ignorando el mismo producto)
    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);

    //Productos con stock bajo: stock < umbral, del menor al mayor
    List<Producto> findByStockLessThanOrderByStockAsc(Integer umbral);

    //Bloquea la fila para actualizar el stock sin choques entre movimientos
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Producto p WHERE p.id = :id")
    Optional<Producto> buscarParaActualizar(@Param("id") Long id);
}
