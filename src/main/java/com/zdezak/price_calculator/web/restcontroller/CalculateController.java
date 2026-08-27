package com.zdezak.price_calculator.web.restcontroller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/calculate")
public class CalculateController {
    
    @PostMapping
    public String calculatePrice(){
        return "something text";
    }
}
