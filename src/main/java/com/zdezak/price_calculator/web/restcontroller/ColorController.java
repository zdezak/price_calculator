package com.zdezak.price_calculator.web.restcontroller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.zdezak.price_calculator.web.dto.ColorDto;

@RestController
@RequestMapping("/colors")
public class ColorController {
    private List<ColorDto> colors = List.of(
            new ColorDto(1L, "Бетон светлый"),
            new ColorDto(2L, "Мокко"),
            new ColorDto(3L, "Санторини белый"));

    @GetMapping
    public List<ColorDto> getAllColors() {
        return colors;
    }
}
