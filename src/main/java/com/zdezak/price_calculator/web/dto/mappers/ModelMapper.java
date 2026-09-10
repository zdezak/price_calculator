package com.zdezak.price_calculator.web.dto.mappers;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.zdezak.price_calculator.domain.entity.Model;
import com.zdezak.price_calculator.web.dto.ModelDto;

@Component 
public class ModelMapper {

    public ModelDto toDto(Model entity) {
        ModelDto dto = new ModelDto(entity.getId(), entity.getName(), entity.getModelType());
        return dto;
    }

    public List<ModelDto> toDto(List<Model> entities) {
        List<ModelDto> dtos = new ArrayList<>();
        for (Model entity : entities) {
            dtos.add(new ModelDto(entity.getId(), entity.getName(), entity.getModelType()));
        }

        return dtos;
    }
}
