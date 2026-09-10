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

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/glasses")
@RequiredArgsConstructor
public class GlassController {

    private final GlassService glassService;
    private final GlassMapper mapper;

    @GetMapping
    public List<GlassDto> getGlassesByModelType(@RequestParam(name = "modelType") String modelType) {
        List<Glass> glasses = glassService.getGlassesByModelType(modelType);
        List<GlassDto> dtos = mapper.toDto(glasses);
        return dtos;
    }
}
