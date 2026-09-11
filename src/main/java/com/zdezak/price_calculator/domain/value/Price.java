package com.zdezak.price_calculator.domain.value;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Price {

    private int basePrice;

    private int colorSurcharge;

    private int glassSurcharge;

    private int sizeSurcharge;

    private int percentSurcharge;

    public int calculateFullPrice() {
        int standardPrice = basePrice + glassSurcharge + colorSurcharge + sizeSurcharge;
        if (percentSurcharge == 0) {
            return standardPrice;
        }
        int fullPrice = standardPrice * (100 + percentSurcharge) / 100;
        return fullPrice;
    }

}
