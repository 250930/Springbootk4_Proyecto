package com.k4.logitrack.model;

import com.k4.logitrack.model.enums.TipoOperacion;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

//La llena sola el AuditoriaListener. Por la API solo se consulta
@Entity
@Table(name = "auditoria")
@Setter @Getter
@NoArgsConstructor @AllArgsConstructor
public class Auditoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_operacion", nullable = false, length = 10)
    private TipoOperacion tipoOperacion;

    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora;

    //Username del token, o "SISTEMA" si no habia sesion
    @Column(nullable = false, length = 50)
    private String usuario;

    //Bodega, Producto, Inventario, Movimiento o Usuario
    @Column(nullable = false, length = 50)
    private String entidad;

    @Column(name = "entidad_id")
    private Long entidadId;

    //JSON con los valores antes del cambio (null en INSERT)
    @Column(name = "valores_anteriores", columnDefinition = "TEXT")
    private String valoresAnteriores;

    //JSON con los valores despues del cambio (null en DELETE)
    @Column(name = "valores_nuevos", columnDefinition = "TEXT")
    private String valoresNuevos;
}
