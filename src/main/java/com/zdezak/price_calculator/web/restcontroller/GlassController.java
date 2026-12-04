package com.zdezak.price_calculator.web.restcontroller;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.zdezak.price_calculator.domain.entity.Glass;
import com.zdezak.price_calculator.service.GlassService;
import com.zdezak.price_calculator.web.dto.GlassDto;
import com.zdezak.price_calculator.web.dto.mappers.GlassMapper;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@Tag(name = "Catalogs", description = "Reference data for calculators")
@RestController
@RequestMapping("/glasses")
@RequiredArgsConstructor
public class GlassController {

    private final GlassService glassService;
    private final GlassMapper mapper;

    @Operation(summary = "Get all glasses for model with requested modelType", description = "Returns a list of glasses matching the specified model type.")
    @GetMapping
    public List<GlassDto> getGlassesByModelType(
            @Parameter(description = "Type of door model", example = "NONE") @RequestParam(name = "modelType") String modelType) {
        List<Glass> glasses = glassService.getGlassesByModelType(modelType);
        List<GlassDto> dtos = mapper.toDto(glasses);
        return dtos;
    }
}
