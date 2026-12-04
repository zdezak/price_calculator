package com.zdezak.price_calculator.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.zdezak.price_calculator.domain.ModelType;
import com.zdezak.price_calculator.domain.entity.Glass;
import com.zdezak.price_calculator.repository.GlassRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GlassService {

    private final GlassRepository glassRepository;

    public List<Glass> getGlassesByModelType(String modelType) {
        List<Glass> glasses = glassRepository.findAll();
        ModelType type = ModelType.fromString(modelType);
        return glasses
                .stream()
                .filter(glass -> glass.getModelType().equals(type))
                .collect(Collectors.toList());
    }
    
}
