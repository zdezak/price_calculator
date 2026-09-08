package com.zdezak.price_calculator.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.zdezak.price_calculator.web.dto.ColorDto;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ColorService {
    private List<ColorDto> colors = List.of(
            new ColorDto(1L, "Бетон светлый"),
            new ColorDto(2L, "Мокко"),
            new ColorDto(3L, "Санторини белый"));

    public List<ColorDto> getAllColors() {
        return colors;
    }
}
