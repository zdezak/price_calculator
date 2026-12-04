package com.zdezak.price_calculator.web.restcontroller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.zdezak.price_calculator.domain.entity.Model;
import com.zdezak.price_calculator.service.ModelService;
import com.zdezak.price_calculator.web.dto.ModelDto;
import com.zdezak.price_calculator.web.dto.mappers.ModelMapper;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@Tag(name = "Catalogs", description = "Reference data for calculators")
@RestController
@RequestMapping("/models")
@RequiredArgsConstructor
public class ModelController {

    private final ModelService modelService;

    private final ModelMapper mapper;

    @Operation(summary = "Get all door models", description = "Returns a list of all door models available in the price list.")
    @GetMapping
    public List<ModelDto> getAllModels() {
        List<Model> models = modelService.getAll();
        List<ModelDto> dtos = mapper.toDto(models);
        return dtos;
    }

}
