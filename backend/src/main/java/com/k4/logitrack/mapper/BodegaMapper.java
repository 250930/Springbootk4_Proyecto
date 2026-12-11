package com.k4.logitrack.mapper;

import com.k4.logitrack.dto.request.BodegaRequestDto;
import com.k4.logitrack.dto.response.BodegaResponseDto;
import com.k4.logitrack.model.Bodega;
import org.springframework.stereotype.Component;

@Component
public class BodegaMapper {

    // DTO A ENTIDAD (el id no se asigna, lo genera la BD)
    public Bodega dtoToEntity(BodegaRequestDto dto) {
        if (dto == null) return null;
        Bodega b = new Bodega();
        b.setNombre(dto.nombre().trim());
        b.setUbicacion(dto.ubicacion().trim());
        b.setCapacidad(dto.capacidad());
        b.setEncargado(dto.encargado().trim());
        return b;
    }

    // ENTIDAD A DTO
    public BodegaResponseDto entityToDto(Bodega bodega) {
        if (bodega == null) return null;
        return new BodegaResponseDto(bodega.getId(), bodega.getNombre(), bodega.getUbicacion(),
                bodega.getCapacidad(), bodega.getEncargado());
    }

    // ACTUALIZAR LA ENTIDAD CON EL DTO
    public void updateEntityFromDto(BodegaRequestDto dto, Bodega b) {
        if (dto == null || b == null) return;
        b.setNombre(dto.nombre().trim());
        b.setUbicacion(dto.ubicacion().trim());
        b.setCapacidad(dto.capacidad());
        b.setEncargado(dto.encargado().trim());
    }
}
