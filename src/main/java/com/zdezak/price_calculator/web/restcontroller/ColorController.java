package com.zdezak.price_calculator.web.restcontroller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.zdezak.price_calculator.service.ColorService;
import com.zdezak.price_calculator.web.dto.ColorDto;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/colors")
@RequiredArgsConstructor 
public class ColorController {

    private final ColorService colorService;

    @GetMapping
    public List<ColorDto> getAllColors() {
        return colorService.getAllColors();
    }
}
