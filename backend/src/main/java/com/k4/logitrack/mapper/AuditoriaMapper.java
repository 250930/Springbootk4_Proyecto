package com.k4.logitrack.mapper;

import com.k4.logitrack.dto.response.AuditoriaResponseDto;
import com.k4.logitrack.model.Auditoria;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class AuditoriaMapper {

    private static final TypeReference<LinkedHashMap<String, Object>> TIPO_MAPA = new TypeReference<>() {
    };

    private final ObjectMapper objectMapper;

    // ENTIDAD A DTO (el texto JSON guardado se devuelve como objeto)
    public AuditoriaResponseDto entityToDto(Auditoria a) {
        if (a == null) return null;
        return new AuditoriaResponseDto(a.getId(), a.getTipoOperacion(), a.getFechaHora(), a.getUsuario(),
                a.getEntidad(), a.getEntidadId(), aMapa(a.getValoresAnteriores()), aMapa(a.getValoresNuevos()));
    }

    private Map<String, Object> aMapa(String json) {
        if (json == null || json.isBlank()) return null;
        try {
            return objectMapper.readValue(json, TIPO_MAPA);
        } catch (JacksonException e) {
            //Si no es un JSON valido se devuelve el texto tal cual
            Map<String, Object> original = new LinkedHashMap<>();
            original.put("valor", json);
            return original;
        }
    }
}
