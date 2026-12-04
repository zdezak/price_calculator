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

import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import lombok.RequiredArgsConstructor;

@Tag(name = "Calculation", description = "Price calculation logic")
@RestController
@RequestMapping("/calculate")
@RequiredArgsConstructor
public class CalculateController {

    private final CalculateService calculateService;
    private final DoorMapper mapper;

    @Operation(summary = "Calculate door price by characteristics", description = "Returns the base price, all applicable surcharges, and the final calculated price.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Return base price, all surcharges and the final calculated price."),
            @ApiResponse(responseCode = "400", description = "Invalid characteristics or entity not found")
    })
    @PostMapping
    public Price calculatePrice(@RequestBody DoorDto dto) {
        Door door = mapper.toEntity(dto);
        return calculateService.calculatePrice(door);
    }
}
