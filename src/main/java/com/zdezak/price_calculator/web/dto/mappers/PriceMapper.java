package com.zdezak.price_calculator.web.dto.mappers;

import org.springframework.stereotype.Component;

import com.zdezak.price_calculator.domain.value.Price;
import com.zdezak.price_calculator.web.dto.PriceDto;

@Component
public class PriceMapper {

    public PriceDto toDto(Price entity) {
        PriceDto priceDto = new PriceDto(entity.getBasePrice(), entity.getColorSurcharge(), entity.getGlassSurcharge(),
                entity.getSizeSurcharge(), entity.getPercentSurcharge(), entity.getFinalPrice());
        return priceDto;
    }

}