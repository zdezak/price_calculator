package com.zdezak.price_calculator.domain.value;

import java.math.BigDecimal;
import java.math.RoundingMode;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class Price {

    private final BigDecimal basePrice;
    @Builder.Default
    private final BigDecimal colorSurcharge = BigDecimal.ZERO;
    @Builder.Default
    private final BigDecimal glassSurcharge = BigDecimal.ZERO;
    @Builder.Default
    private final BigDecimal sizeSurcharge = BigDecimal.ZERO;
    @Builder.Default
    private final BigDecimal percentSurcharge = BigDecimal.ZERO;

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    public BigDecimal getFinalPrice() {
        BigDecimal standardPrice = basePrice
                .add(colorSurcharge)
                .add(glassSurcharge)
                .add(sizeSurcharge);
        if (percentSurcharge.compareTo(BigDecimal.ZERO) == 0) {
            return standardPrice;
        }

        BigDecimal fullPrice = standardPrice
                .multiply(HUNDRED.add(percentSurcharge))
                .divide(HUNDRED, 2, RoundingMode.HALF_UP);
        return fullPrice;
    }

}
