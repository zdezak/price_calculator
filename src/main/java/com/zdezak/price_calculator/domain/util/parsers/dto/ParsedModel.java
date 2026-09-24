package com.zdezak.price_calculator.domain.util.parsers.dto;

import java.math.BigDecimal;

import com.zdezak.price_calculator.domain.ModelType;

public record ParsedModel(String name, ModelType type, BigDecimal basePrice) {}
