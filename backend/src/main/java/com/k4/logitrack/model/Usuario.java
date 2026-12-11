package com.k4.logitrack.model;

import com.k4.logitrack.model.enums.Rol;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.LinkedHashMap;
import java.util.Map;

//La contrasena se guarda cifrada con BCrypt
@Entity
@Table(name = "usuario")
@Setter @Getter
@NoArgsConstructor @AllArgsConstructor
public class Usuario extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, length = 50, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING) // se guarda como texto: 'ADMIN' / 'EMPLEADO'
    @Column(nullable = false, length = 20)
    private Rol rol;

    //Valores que se guardan en la auditoria (sin la contrasena)
    @Override
    public Map<String, Object> valoresAuditables() {
        Map<String, Object> valores = new LinkedHashMap<>();
        valores.put("id", id);
        valores.put("nombre", nombre);
        valores.put("username", username);
        valores.put("rol", rol);
        return valores;
    }
}
