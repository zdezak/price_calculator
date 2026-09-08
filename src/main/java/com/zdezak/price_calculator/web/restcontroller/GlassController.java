package com.zdezak.price_calculator.web.restcontroller;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.zdezak.price_calculator.service.GlassService;
import com.zdezak.price_calculator.web.dto.GlassDto;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/glasses")
@RequiredArgsConstructor 
public class GlassController {

    private final GlassService glassService;

    @GetMapping
    public List<GlassDto> getGlassesByModelType(@RequestParam(name = "modelType") String modelType) {
        return glassService.getGlassesByModelType(modelType);
    }
}
