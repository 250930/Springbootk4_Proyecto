package com.k4.logitrack.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.LinkedHashMap;
import java.util.Map;

//capacidad = unidades maximas que caben en la bodega
@Entity
@Table(name = "bodega")
@Setter @Getter
@NoArgsConstructor @AllArgsConstructor
public class Bodega extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100, unique = true)
    private String nombre;

    @Column(nullable = false, length = 150)
    private String ubicacion;

    @Column(nullable = false)
    private Integer capacidad;

    @Column(nullable = false, length = 100)
    private String encargado;

    //Valores que se guardan en la auditoria
    @Override
    public Map<String, Object> valoresAuditables() {
        Map<String, Object> valores = new LinkedHashMap<>();
        valores.put("id", id);
        valores.put("nombre", nombre);
        valores.put("ubicacion", ubicacion);
        valores.put("capacidad", capacidad);
        valores.put("encargado", encargado);
        return valores;
    }
}
