package com.k4.logitrack.model;

import com.k4.logitrack.audit.AuditoriaListener;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Transient;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;

//Las entidades que heredan de esta clase se auditan solas (AuditoriaListener).
//@MappedSuperclass: no es una tabla, solo comparte codigo con las hijas.
@MappedSuperclass
@EntityListeners(AuditoriaListener.class)
public abstract class EntidadAuditable {

    //Como estaban los datos al leerlos de la BD (para saber los valores anteriores).
    //@Transient: no es columna, solo esta en memoria
    @Transient
    @Getter @Setter
    private String estadoAuditoria;

    //Cada hija ya lo tiene con el @Getter de Lombok
    public abstract Long getId();

    //Lo que se guarda en la auditoria. Cada entidad decide que mostrar (Usuario no muestra la contrasena)
    public abstract Map<String, Object> valoresAuditables();

    //Movimiento lo cambia a false porque nunca se edita ni se elimina
    public boolean guardarEstadoAlCargar() {
        return true;
    }
}
