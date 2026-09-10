package com.zdezak.price_calculator.web.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DoorDto {
    private Long modelId;
    private Long colorId;
    private Long glassId;
    private int height;
    private int width;
}
