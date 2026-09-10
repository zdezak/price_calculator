package com.zdezak.price_calculator.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.zdezak.price_calculator.domain.entity.Color;
import com.zdezak.price_calculator.repository.ColorRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ColorService {

    private final ColorRepository colorRepository;

    public List<Color> getAllColors() {
        return colorRepository.findAll();
    }
}
