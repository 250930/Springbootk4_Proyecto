package com.k4.logitrack.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

//stock = total en todas las bodegas. Solo cambia con los movimientos
@Entity
@Table(name = "producto")
@Setter @Getter
@NoArgsConstructor @AllArgsConstructor
public class Producto extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100, unique = true)
    private String nombre;

    @Column(nullable = false, length = 50)
    private String categoria;

    @Column(nullable = false)
    private Integer stock;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal precio;

    //Valores que se guardan en la auditoria
    @Override
    public Map<String, Object> valoresAuditables() {
        Map<String, Object> valores = new LinkedHashMap<>();
        valores.put("id", id);
        valores.put("nombre", nombre);
        valores.put("categoria", categoria);
        valores.put("stock", stock);
        valores.put("precio", precio);
        return valores;
    }
}
