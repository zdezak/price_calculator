package com.zdezak.price_calculator.service;

import org.springframework.stereotype.Service;

import com.zdezak.price_calculator.repository.ColorRepository;
import com.zdezak.price_calculator.repository.GlassRepository;
import com.zdezak.price_calculator.repository.ModelRepository;
import com.zdezak.price_calculator.repository.SizeRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CalculateService {

    private final ModelRepository modelRepository;
    private final GlassRepository glassRepository;
    private final ColorRepository colorRepository;
    private final SizeRepository sIzeRepository;

    public String calculatePrice() {
        return "something text";
    }
}
