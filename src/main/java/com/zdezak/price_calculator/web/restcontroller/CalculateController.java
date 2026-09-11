package com.zdezak.price_calculator.web.restcontroller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.zdezak.price_calculator.domain.value.Door;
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
    public String calculatePrice(@RequestBody DoorDto doorDto) {
        Door door = mapper.toEntity(doorDto);
        return calculateService.calculatePrice(door);
    }
}
