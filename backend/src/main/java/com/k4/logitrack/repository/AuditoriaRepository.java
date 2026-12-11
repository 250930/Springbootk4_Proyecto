package com.k4.logitrack.repository;

import com.k4.logitrack.model.Auditoria;
import com.k4.logitrack.model.enums.TipoOperacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

//Solo consultas: los registros los inserta AuditoriaListener
@Repository
public interface AuditoriaRepository extends JpaRepository<Auditoria, Long> {

    List<Auditoria> findAllByOrderByFechaHoraDesc();

    //Auditorias por usuario
    List<Auditoria> findByUsuarioIgnoreCaseOrderByFechaHoraDesc(String usuario);

    //Auditorias por tipo de operacion (INSERT, UPDATE, DELETE)
    List<Auditoria> findByTipoOperacionOrderByFechaHoraDesc(TipoOperacion tipoOperacion);

    //Historial de una entidad, o de un registro puntual con su id
    List<Auditoria> findByEntidadIgnoreCaseOrderByFechaHoraDesc(String entidad);

    List<Auditoria> findByEntidadIgnoreCaseAndEntidadIdOrderByFechaHoraDesc(String entidad, Long entidadId);
}
