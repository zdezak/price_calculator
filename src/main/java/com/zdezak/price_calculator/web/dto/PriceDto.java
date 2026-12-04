package com.zdezak.price_calculator.web.dto;

import java.math.BigDecimal;

public record PriceDto(
    BigDecimal basePrice,
    BigDecimal colorSurcharge,
    BigDecimal glassSurcharge,
    BigDecimal sizeSurcharge,
    BigDecimal percentSurcharge,
    BigDecimal finalPrice
) {}
