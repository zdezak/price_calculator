package com.zdezak.price_calculator.web.restcontroller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.zdezak.price_calculator.domain.entity.Color;
import com.zdezak.price_calculator.service.ColorService;
import com.zdezak.price_calculator.web.dto.ColorDto;
import com.zdezak.price_calculator.web.dto.mappers.ColorMapper;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@Tag(name = "Catalogs", description = "Reference data for calculators")
@RestController
@RequestMapping("/colors")
@RequiredArgsConstructor
public class ColorController {

    private final ColorService colorService;
    private final ColorMapper mapper;

    @Operation(summary = "Get all colors", description = "Returns a list of all colors available in the price list.")
    @GetMapping
    public List<ColorDto> getAllColors() {
        List<Color> colors = colorService.getAllColors();
        List<ColorDto> dtos = mapper.toDto(colors);
        return dtos;
    }
}
