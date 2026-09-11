package com.zdezak.price_calculator.web.dto.mappers;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.zdezak.price_calculator.domain.value.Door;
import com.zdezak.price_calculator.web.dto.DoorDto;

@Component
public class DoorMapper {

    public DoorDto toDto(Door entity) {
        DoorDto dto = new DoorDto(entity.getModelId(), entity.getColorId(), entity.getGlassId(), entity.getHeight(), entity.getWidth());
        return dto;
    }

    public List<DoorDto> toDto(List<Door> entities) {
        List<DoorDto> dtos = new ArrayList<>();
        for (Door entity : entities) {
            dtos.add(new DoorDto(entity.getModelId(), entity.getColorId(), entity.getGlassId(), entity.getHeight(), entity.getWidth()));
        }

        return dtos;
    }

    public Door toEntity(DoorDto dto){
        Door entity = new Door(dto.getModelId(), dto.getColorId(), dto.getGlassId(),dto.getHeight(), dto.getWidth());
        return entity;
    }
}
