package com.k4.logitrack.model;

import com.k4.logitrack.model.enums.TipoMovimiento;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

//ENTRADA: solo destino | SALIDA: solo origen | TRANSFERENCIA: las dos
@Entity
@Table(name = "movimiento")
@Setter @Getter
@NoArgsConstructor @AllArgsConstructor
public class Movimiento extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //La pone el sistema al registrar el movimiento
    @Column(nullable = false)
    private LocalDateTime fecha;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoMovimiento tipo;

    //Quien registro el movimiento (sale del token)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bodega_origen_id")
    private Bodega bodegaOrigen;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bodega_destino_id")
    private Bodega bodegaDestino;

    //Se guardan junto con el movimiento (cascade)
    @OneToMany(mappedBy = "movimiento", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetalleMovimiento> detalles = new ArrayList<>();

    //Agrega el detalle y le asigna este movimiento
    public void agregarDetalle(DetalleMovimiento detalle) {
        detalle.setMovimiento(this);
        this.detalles.add(detalle);
    }

    //Valores que se guardan en la auditoria: cabecera + productos y cantidades
    @Override
    public Map<String, Object> valoresAuditables() {
        Map<String, Object> valores = new LinkedHashMap<>();
        valores.put("id", id);
        valores.put("fecha", fecha);
        valores.put("tipo", tipo);
        valores.put("usuarioId", usuario != null ? usuario.getId() : null);
        valores.put("bodegaOrigenId", bodegaOrigen != null ? bodegaOrigen.getId() : null);
        valores.put("bodegaDestinoId", bodegaDestino != null ? bodegaDestino.getId() : null);
        List<Map<String, Object>> productos = new ArrayList<>();
        for (DetalleMovimiento d : detalles) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("productoId", d.getProducto() != null ? d.getProducto().getId() : null);
            item.put("cantidad", d.getCantidad());
            productos.add(item);
        }
        valores.put("detalles", productos);
        return valores;
    }

    //No se editan ni se eliminan, asi que no hace falta guardar como estaban
    @Override
    public boolean guardarEstadoAlCargar() {
        return false;
    }
}
