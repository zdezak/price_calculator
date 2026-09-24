package com.zdezak.price_calculator.domain.util.parsers.dto;

import java.math.BigDecimal;

public record ParsedModelColor(String modelName, String colorName, BigDecimal surcharge) {}

