package com.zdezak.price_calculator.web.dto.mappers;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.zdezak.price_calculator.domain.entity.Glass;
import com.zdezak.price_calculator.web.dto.GlassDto;

@Component
public class GlassMapper {
    
    public GlassDto toDto(Glass entity) {
        GlassDto dto = new GlassDto(entity.getId(), entity.getName(), entity.getModelType());
        return dto;
    }

    public List<GlassDto> toDto(List<Glass> entities) {
        List<GlassDto> dtos = new ArrayList<>();
        for (Glass entity : entities) {
            dtos.add(new GlassDto(entity.getId(), entity.getName(), entity.getModelType()));
        }

        return dtos;
    }
}
