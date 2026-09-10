package com.zdezak.price_calculator.web.restcontroller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.zdezak.price_calculator.service.CalculateService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/calculate")
@RequiredArgsConstructor 
public class CalculateController {
    
    private final CalculateService calculateService;

    @PostMapping
    public String calculatePrice(){
        return calculateService.calculatePrice();
    }
}
