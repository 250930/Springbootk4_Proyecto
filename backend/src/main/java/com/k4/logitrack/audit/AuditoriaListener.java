package com.k4.logitrack.audit;

import com.k4.logitrack.model.EntidadAuditable;
import com.k4.logitrack.model.enums.TipoOperacion;
import com.k4.logitrack.security.SecurityUtils;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PostPersist;
import jakarta.persistence.PostRemove;
import jakarta.persistence.PostUpdate;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Objects;

/*
 * Listener de auditoria: cada vez que se inserta, actualiza o elimina una entidad
 * guarda un registro en la tabla auditoria con los valores de antes y de despues.
 * Se usa JdbcTemplate porque no se puede guardar otra entidad mientras Hibernate esta guardando.
 */
@Component
public class AuditoriaListener {

    private static final String SQL_INSERT = """
            INSERT INTO auditoria
                (tipo_operacion, fecha_hora, usuario, entidad, entidad_id, valores_anteriores, valores_nuevos)
            VALUES (?, ?, ?, ?, ?, ?, ?)""";

    //ObjectProvider: los beans se piden cuando se usan, asi no hay problemas al arrancar
    private final ObjectProvider<JdbcTemplate> jdbcTemplate;
    private final ObjectProvider<ObjectMapper> objectMapper;

    public AuditoriaListener(ObjectProvider<JdbcTemplate> jdbcTemplate, ObjectProvider<ObjectMapper> objectMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = objectMapper;
    }

    //Al leer de la BD guardamos como estaban los datos (seran los valores anteriores)
    @PostLoad
    public void alCargar(EntidadAuditable entidad) {
        if (entidad.guardarEstadoAlCargar()) {
            entidad.setEstadoAuditoria(aJson(entidad));
        }
    }

    @PostPersist
    public void alInsertar(EntidadAuditable entidad) {
        String nuevos = aJson(entidad);
        registrar(TipoOperacion.INSERT, entidad, null, nuevos);
        entidad.setEstadoAuditoria(nuevos);
    }

    @PostUpdate
    public void alActualizar(EntidadAuditable entidad) {
        String anteriores = entidad.getEstadoAuditoria();
        String nuevos = aJson(entidad);
        //Si nada cambio no se registra
        if (Objects.equals(anteriores, nuevos)) return;
        registrar(TipoOperacion.UPDATE, entidad, anteriores, nuevos);
        entidad.setEstadoAuditoria(nuevos);
    }

    @PostRemove
    public void alEliminar(EntidadAuditable entidad) {
        String anteriores = entidad.getEstadoAuditoria() != null ? entidad.getEstadoAuditoria() : aJson(entidad);
        registrar(TipoOperacion.DELETE, entidad, anteriores, null);
    }

    private void registrar(TipoOperacion tipo, EntidadAuditable entidad, String anteriores, String nuevos) {
        jdbcTemplate.getObject().update(SQL_INSERT,
                tipo.name(),
                Timestamp.valueOf(LocalDateTime.now()),
                SecurityUtils.usernameActual(),
                entidad.getClass().getSimpleName(),
                entidad.getId(),
                anteriores,
                nuevos);
    }

    private String aJson(EntidadAuditable entidad) {
        return objectMapper.getObject().writeValueAsString(entidad.valoresAuditables());
    }
}
