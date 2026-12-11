package com.k4.logitrack.mapper;

import com.k4.logitrack.dto.request.RegisterRequestDto;
import com.k4.logitrack.dto.response.UsuarioResponseDto;
import com.k4.logitrack.model.Usuario;
import com.k4.logitrack.model.enums.Rol;
import org.springframework.stereotype.Component;

@Component
public class UsuarioMapper {

    // DTO A ENTIDAD (la contrasena ya viene cifrada y el rol siempre es EMPLEADO)
    public Usuario dtoToEntity(RegisterRequestDto dto, String passwordCifrada) {
        if (dto == null) return null;
        Usuario u = new Usuario();
        u.setNombre(dto.nombre().trim());
        u.setUsername(dto.username().trim());
        u.setPassword(passwordCifrada);
        u.setRol(Rol.EMPLEADO);
        return u;
    }

    // ENTIDAD A DTO (sin contrasena)
    public UsuarioResponseDto entityToDto(Usuario usuario) {
        if (usuario == null) return null;
        return new UsuarioResponseDto(usuario.getId(), usuario.getNombre(), usuario.getUsername(), usuario.getRol());
    }
}
