package com.zdezak.price_calculator.web.restcontroller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.zdezak.price_calculator.domain.entity.Model;
import com.zdezak.price_calculator.service.ModelService;
import com.zdezak.price_calculator.web.dto.ModelDto;
import com.zdezak.price_calculator.web.dto.mappers.ModelMapper;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/models")
@RequiredArgsConstructor
public class ModelController {

    private final ModelService modelService;

    private final ModelMapper mapper;

    @GetMapping
    public List<ModelDto> getAllModel() {
        List<Model> models = modelService.getAll();
        List<ModelDto> dtos = mapper.toDto(models);
        return dtos;
    }

}
