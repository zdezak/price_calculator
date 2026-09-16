package com.zdezak.price_calculator.service;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

import com.zdezak.price_calculator.domain.exception.InvalidSizeException;
import com.zdezak.price_calculator.domain.exception.ResourceNotFoundException;
import com.zdezak.price_calculator.domain.value.Door;
import com.zdezak.price_calculator.domain.value.Price;
import com.zdezak.price_calculator.repository.ColorRepository;
import com.zdezak.price_calculator.repository.GlassRepository;
import com.zdezak.price_calculator.repository.ModelColorSurchargeRepository;
import com.zdezak.price_calculator.repository.ModelGlassSurchargeRepository;
import com.zdezak.price_calculator.repository.ModelRepository;
import com.zdezak.price_calculator.repository.SizeRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CalculateService {

    private final ModelRepository modelRepository;
    private final GlassRepository glassRepository;
    private final ColorRepository colorRepository;
    private final SizeRepository sizeRepository;
    private final ModelColorSurchargeRepository modelColorSurchargeRepository;
    private final ModelGlassSurchargeRepository modelGlassSurchargeRepository;

    private final int CROSS_WIDTH = 900;
    private final int MIN_HEIGHT = 350;
    private final int MAX_HEIGHT = 2350;
    private final int CROSS_HEIGHT = 2059;
    private final int STANDARD_HEIGHT = 2000;
    private final int MIN_WIDTH = 350;
    private final int MAX_WIDTH = 1100;
    private final int[] STANDARD_WIDTHS = { 400, 600, 700, 800, 900 };
    private final int SIZE_SURCHARGE_VALUE = 300;

    public Price calculatePrice(Door door) {

        BigDecimal basePrice = modelRepository.findById(door.getModelId())
                .orElseThrow(() -> new ResourceNotFoundException("Model not found with id=" + door.getModelId()))
                .getBasePrice();
        BigDecimal colorSurcharge = modelColorSurchargeRepository
                .findByModelIdAndColorId(door.getModelId(), door.getColorId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("No color surcharge for modelId=" + door.getModelId()
                                + " and colorId=" + door.getColorId()))
                .getSurchargeValue();

        BigDecimal glassSurcharge = modelGlassSurchargeRepository
                .findByModelIdAndGlassId(door.getModelId(), door.getGlassId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No glass surcharge for modelId=" + door.getModelId()
                                + " and glassId=" + door.getGlassId()))
                .getSurchargeValue();

        BigDecimal sizeSurcharge = BigDecimal.valueOf(calculateSizeSurcharge(door.getWidth()));

        BigDecimal percentSurcharge = BigDecimal.valueOf(calculatePercentSurcharge(door.getHeight(), door.getWidth()));

        Price price = Price.builder()
                .basePrice(basePrice)
                .colorSurcharge(colorSurcharge)
                .glassSurcharge(glassSurcharge)
                .sizeSurcharge(sizeSurcharge)
                .percentSurcharge(percentSurcharge)
                .build();

        return price;
    }

    private int calculatePercentSurcharge(int height, int width) {
        if (height > MAX_HEIGHT || height < MIN_HEIGHT) {
            throw new InvalidSizeException(
                    "Height " + height + " mm must be between " + MIN_HEIGHT + " and " + MAX_HEIGHT + " mm");
        }
        if (width < MIN_WIDTH || width > MAX_WIDTH) {
            throw new InvalidSizeException(
                    "Width " + width + " mm must be between " + MIN_WIDTH + " and " + MAX_WIDTH + " mm");
        }
        if (isStandardSize(height, width)) {
            return 0;
        }
        if (height > CROSS_HEIGHT) {
            return 30;
        }
        return 20;
    }

    private boolean isStandardSize(int height, int width) {
        if (height != STANDARD_HEIGHT)
            return false;
        for (int st_width : STANDARD_WIDTHS) {
            if (st_width == width) {
                return true;
            }
        }
        return false;
    }

    private int calculateSizeSurcharge(int width) {
        if (width >= CROSS_WIDTH) {
            return SIZE_SURCHARGE_VALUE;
        }
        return 0;
    }
}
