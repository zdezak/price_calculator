package com.zdezak.price_calculator.web.restcontroller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.zdezak.price_calculator.domain.value.Door;
import com.zdezak.price_calculator.domain.value.Price;
import com.zdezak.price_calculator.service.CalculateService;
import com.zdezak.price_calculator.web.dto.DoorDto;
import com.zdezak.price_calculator.web.dto.mappers.DoorMapper;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/calculate")
@RequiredArgsConstructor
public class CalculateController {

    private final CalculateService calculateService;
    private final DoorMapper mapper;

    @PostMapping
    public Price calculatePrice(@RequestBody DoorDto dto) {
        Door door = mapper.toEntity(dto);
        return calculateService.calculatePrice(door);
    }
}
