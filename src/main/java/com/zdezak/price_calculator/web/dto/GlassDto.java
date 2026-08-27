package com.zdezak.price_calculator.web.dto;

import com.zdezak.price_calculator.domain.ModelType;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GlassDto {

    private Long id;

    private String name;

    private ModelType modelType;
    
}
