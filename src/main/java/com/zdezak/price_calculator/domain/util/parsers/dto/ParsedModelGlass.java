package com.zdezak.price_calculator.domain.util.parsers.dto;

import java.math.BigDecimal;

public record ParsedModelGlass(String modelName, String glassName, BigDecimal surcharge) {}
