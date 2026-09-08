package com.zdezak.price_calculator.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.zdezak.price_calculator.domain.ModelType;
import com.zdezak.price_calculator.web.dto.ModelDto;

@Service
public class ModelService {
    private List<ModelDto> models = List.of(
            new ModelDto(1L, "Х", ModelType.NONE),
            new ModelDto(2L, "1Х", ModelType.GLASS),
            new ModelDto(3L, "2Х", ModelType.GLASS));

    public List<ModelDto> getAll() {
        return  models;
    }
}
