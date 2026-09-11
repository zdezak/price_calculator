package com.zdezak.price_calculator.domain.value;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Door {
    private Long modelId;
    private Long colorId;
    private Long glassId;
    private int height;
    private int width;
}
