package com.zdezak.price_calculator.service;

import org.springframework.stereotype.Service;

import com.zdezak.price_calculator.domain.exception.InvalidSizeException;
import com.zdezak.price_calculator.domain.value.Door;
import com.zdezak.price_calculator.domain.value.Price;
import com.zdezak.price_calculator.repository.ColorRepository;
import com.zdezak.price_calculator.repository.GlassRepository;
import com.zdezak.price_calculator.repository.ModelRepository;
import com.zdezak.price_calculator.repository.SizeRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CalculateService {

    private final ModelRepository modelRepository;
    private final GlassRepository glassRepository;
    private final ColorRepository colorRepository;
    private final SizeRepository sIzeRepository;

    private final int CROSS_WIDTH = 900;
    private final int MIN_HEIGHT = 350;
    private final int MAX_HEIGHT = 2350;
    private final int CROSS_HEIGHT = 2059;
    private final int STANDARD_HEIGHT = 2000;
    private final int MIN_WIDTH = 350;
    private final int MAX_WIDTH = 1100;
    private final int[] STANDARD_WIDTHS = { 400, 600, 700, 800, 900 };
    private final int SIZE_SURCHARGE_VALUE = 300;

    public String calculatePrice(Door door) {

        Price price = new Price();
        price.setBasePrice(modelRepository.getReferenceById(door.getModelId()).getBasePrice());
        price.setColorSurcharge(colorRepository.getReferenceById(door.getColorId()).getSurchargeValue());
        price.setGlassSurcharge(glassRepository.getReferenceById(door.getGlassId()).getSurchargeValue());
        price.setSizeSurcharge(calculateSizeSurcharge(door.getWidth()));
        price.setPercentSurcharge(calculatePercentSurcharge(door.getHeight(), door.getWidth()));
        int fullPrice = price.calculateFullPrice();
        return "(" + price.getBasePrice() + "+" + price.getColorSurcharge() + "+" + price.getGlassSurcharge() + "+"
                + price.getSizeSurcharge() + ") X " + (100 + price.getPercentSurcharge()) + "% = "
                + fullPrice;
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
