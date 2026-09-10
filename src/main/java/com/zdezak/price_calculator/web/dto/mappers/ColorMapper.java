package com.zdezak.price_calculator.web.dto.mappers;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.zdezak.price_calculator.domain.entity.Color;
import com.zdezak.price_calculator.web.dto.ColorDto;

@Component
public class ColorMapper {

    public ColorDto toDto(Color entity) {
        ColorDto dto = new ColorDto(entity.getId(), entity.getName());
        return dto;
    }

    public List<ColorDto> toDto(List<Color> entities) {
        List<ColorDto> dtos = new ArrayList<>();
        for (Color entity : entities) {
            dtos.add(new ColorDto(entity.getId(), entity.getName()));
        }

        return dtos;
    }
}
