package com.k4.logitrack.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.LinkedHashMap;
import java.util.Map;

//Cuanto hay de un producto en una bodega. Solo cambia con los movimientos
@Entity
@Table(name = "inventario",
        uniqueConstraints = @UniqueConstraint(columnNames = {"bodega_id", "producto_id"}))
@Setter @Getter
@NoArgsConstructor @AllArgsConstructor
public class Inventario extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bodega_id", nullable = false)
    private Bodega bodega;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    @Column(nullable = false)
    private Integer cantidad;

    //Valores que se guardan en la auditoria (de las relaciones solo va el id)
    @Override
    public Map<String, Object> valoresAuditables() {
        Map<String, Object> valores = new LinkedHashMap<>();
        valores.put("id", id);
        valores.put("bodegaId", bodega != null ? bodega.getId() : null);
        valores.put("productoId", producto != null ? producto.getId() : null);
        valores.put("cantidad", cantidad);
        return valores;
    }
}
