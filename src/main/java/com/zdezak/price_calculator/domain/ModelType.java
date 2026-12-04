package com.zdezak.price_calculator.domain;

import java.util.Arrays;
import java.util.stream.Collectors;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum ModelType {
    NONE,
    GLASS,
    PICTUREONGLASS,
    PICTUREONMIRROR,
    MIRROR;

    @JsonCreator
    public static ModelType fromString(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Parameter 'modelType' must not be empty. Allowed values: " + getAllowedValues());
        }
        try {
            value = value.toUpperCase();
            return ModelType.valueOf(value);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Invalid value for parameter 'modelType': " + value + ". Allowed values: " + getAllowedValues());
        }

    }

    private static String getAllowedValues() {
        return Arrays.stream(ModelType.values())
                .map(Enum::name)
                .collect(Collectors.joining(", "));
    }
}
