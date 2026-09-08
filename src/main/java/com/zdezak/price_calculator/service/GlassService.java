package com.zdezak.price_calculator.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.zdezak.price_calculator.domain.ModelType;
import com.zdezak.price_calculator.web.dto.GlassDto;

@Service
public class GlassService {
    private List<GlassDto> glasses = List.of(
            new GlassDto(1L, "Сатин", ModelType.GLASS),
            new GlassDto(2L, "Нет", ModelType.NONE),
            new GlassDto(3L, "Графит", ModelType.GLASS));

    public List<GlassDto> getGlassesByModelType(String modelType) {
        ModelType type = ModelType.valueOf(modelType);
        return glasses
                .stream()
                .filter(glass -> glass.getModelType().equals(type))
                .collect(Collectors.toList());
    }

}
