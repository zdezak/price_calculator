package com.zdezak.price_calculator.web.restcontroller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.zdezak.price_calculator.domain.ModelType;
import com.zdezak.price_calculator.web.dto.ModelDto;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/models")
@RequiredArgsConstructor
public class ModelController {

    private List<ModelDto> models = List.of(
            new ModelDto(1L, "Х", ModelType.NONE),
            new ModelDto(2L, "1Х", ModelType.GLASS),
            new ModelDto(3L, "2Х", ModelType.GLASS));

    @GetMapping
    public List<ModelDto> getAllModel() {
        return models;
    }

}
