package com.zdezak.price_calculator.web.restcontroller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.zdezak.price_calculator.domain.ModelType;
import com.zdezak.price_calculator.web.dto.GlassDto;

@RestController
@RequestMapping("/glasses")
public class GlassController {

    private List<GlassDto> glasses = List.of(
            new GlassDto(1L, "Сатин", ModelType.GLASS),
            new GlassDto(2L, "Нет", ModelType.NONE),
            new GlassDto(3L, "Графит", ModelType.GLASS));

    @GetMapping
    public List<GlassDto> getAllGlassesWithModelType(@RequestParam(name = "modelType") String modelType) {
        return glasses
                .stream()
                .filter(glass -> glass.getModelType().name().equals(modelType))
                .collect(Collectors.toList());
    };

}
