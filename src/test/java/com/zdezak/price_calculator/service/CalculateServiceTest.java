package com.zdezak.price_calculator.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.zdezak.price_calculator.domain.entity.Color;
import com.zdezak.price_calculator.domain.entity.Glass;
import com.zdezak.price_calculator.domain.entity.Model;
import com.zdezak.price_calculator.domain.entity.ModelColorSurcharge;
import com.zdezak.price_calculator.domain.entity.ModelGlassSurcharge;
import com.zdezak.price_calculator.domain.exception.InvalidSizeException;
import com.zdezak.price_calculator.domain.value.Door;
import com.zdezak.price_calculator.domain.value.Price;
import com.zdezak.price_calculator.repository.ColorRepository;
import com.zdezak.price_calculator.repository.GlassRepository;
import com.zdezak.price_calculator.repository.ModelColorSurchargeRepository;
import com.zdezak.price_calculator.repository.ModelGlassSurchargeRepository;
import com.zdezak.price_calculator.repository.ModelRepository;
import com.zdezak.price_calculator.repository.SizeRepository;

@ExtendWith(MockitoExtension.class)
public class CalculateServiceTest {
    @Mock
    private ModelRepository modelRepository;
    @Mock
    private GlassRepository glassRepository;
    @Mock
    private ColorRepository colorRepository;
    @Mock
    private SizeRepository sizeRepository;
    @Mock
    private ModelColorSurchargeRepository modelColorSurchargeRepository;
    @Mock
    private ModelGlassSurchargeRepository modelGlassSurchargeRepository;

    @InjectMocks
    private CalculateService calculateService;

    private void stubRepositories(BigDecimal basePrice, BigDecimal colorSurcharge, BigDecimal glassSurcharge) {
        Model model = new Model();
        model.setBasePrice(basePrice);
        ModelColorSurcharge modelColorSurcharge = new ModelColorSurcharge();
        modelColorSurcharge.setColor(new Color());
        modelColorSurcharge.setModel(model);
        modelColorSurcharge.setSurchargeValue(colorSurcharge);
        when(modelRepository.findById(1L)).thenReturn(Optional.of(model));
        when(modelColorSurchargeRepository.findByModelIdAndColorId(1L, 1L))
                .thenReturn(Optional.of(modelColorSurcharge));
        ModelGlassSurcharge modelGlassSurcharge = new ModelGlassSurcharge();
        modelGlassSurcharge.setModel(model);
        modelGlassSurcharge.setGlass(new Glass());
        modelGlassSurcharge.setSurchargeValue(glassSurcharge);
        when(modelGlassSurchargeRepository.findByModelIdAndGlassId(1L, 1L))
                .thenReturn(Optional.of(modelGlassSurcharge));
    }

    @ParameterizedTest
    @CsvSource({ "2000,400", "2000,600", "2000,700", "2000,800" })
    void shouldReturnBasePriceOnly_whenSizeIsStandard(int height, int width) {
        Door door = new Door(1L, 1L, 1L, height, width);

        stubRepositories(new BigDecimal(1000), BigDecimal.ZERO, BigDecimal.ZERO);

        Price result = calculateService.calculatePrice(door);

        assertEquals(0, result.getFinalPrice().compareTo(new BigDecimal("1000")));
    }

    @Test
    void shouldAdd300Surcharge_whenWidth900() {
        Door door = new Door(1L, 1L, 1L, 2000, 900);

        stubRepositories(new BigDecimal(1000), BigDecimal.ZERO, BigDecimal.ZERO);

        Price result = calculateService.calculatePrice(door);

        assertEquals(0, result.getFinalPrice().compareTo(new BigDecimal("1300")));
    }

    @Test
    void shouldApply20Percent_whenWidthIsNotStandardAndHeightIs2000() {
        Door door = new Door(1L, 1L, 1L, 2000, 500);

        stubRepositories(new BigDecimal(1000), BigDecimal.ZERO, BigDecimal.ZERO);

        Price result = calculateService.calculatePrice(door);

        assertEquals(0, result.getFinalPrice().compareTo(new BigDecimal("1200")));
    }

    @Test
    void shouldApply20PercentAnd300Surcharge_whenHeightIs1900AndWidthIs900() {
        Door door = new Door(1L, 1L, 1L, 1900, 900);

        stubRepositories(new BigDecimal(1000), BigDecimal.ZERO, BigDecimal.ZERO);

        Price result = calculateService.calculatePrice(door);

        assertEquals(0, result.getFinalPrice().compareTo(new BigDecimal("1560")));
    }

    @Test
    void shouldApply30PercentAnd300Surcharge_whenHeightIs2060AndWidthIs900() {
        Door door = new Door(1L, 1L, 1L, 2060, 900);

        stubRepositories(new BigDecimal(1000), BigDecimal.ZERO, BigDecimal.ZERO);

        Price result = calculateService.calculatePrice(door);

        assertEquals(0, result.getFinalPrice().compareTo(new BigDecimal("1690")));
    }

    @Test
    void shouldApply30Percent_whenHeightIs2060() {
        Door door = new Door(1L, 1L, 1L, 2060, 800);

        stubRepositories(new BigDecimal(1000), BigDecimal.ZERO, BigDecimal.ZERO);

        Price result = calculateService.calculatePrice(door);

        assertEquals(0, result.getFinalPrice().compareTo(new BigDecimal("1300")));
    }

    @Test
    void shouldThrowInvalidSizeException_whenHeightExceedsMax() {
        Door door = new Door(1L, 1L, 1L, 2500, 800);

        stubRepositories(new BigDecimal(1000), BigDecimal.ZERO, BigDecimal.ZERO);

        InvalidSizeException ex = assertThrows(InvalidSizeException.class,
                () -> calculateService.calculatePrice(door));
        assertTrue(ex.getMessage().contains("2500"));
    }

    @Test
    void shouldThrowInvalidSizeException_whenWidthExceedsMax() {
        Door door = new Door(1L, 1L, 1L, 2000, 1200);

        stubRepositories(new BigDecimal(1000), BigDecimal.ZERO, BigDecimal.ZERO);

        InvalidSizeException ex = assertThrows(InvalidSizeException.class,
                () -> calculateService.calculatePrice(door));
        assertTrue(ex.getMessage().contains("1200"));
    }

    @Test
    void shouldThrowInvalidSizeException_whenWidthBelowMin() {
        Door door = new Door(1L, 1L, 1L, 2060, 100);

        stubRepositories(new BigDecimal(1000), BigDecimal.ZERO, BigDecimal.ZERO);

        InvalidSizeException ex = assertThrows(InvalidSizeException.class,
                () -> calculateService.calculatePrice(door));
        assertTrue(ex.getMessage().contains("100"));
    }

    @Test
    void shouldApply20Percent_whenHeightIsLowNonStandard() {
        Door door = new Door(1L, 1L, 1L, 480, 800);

        stubRepositories(new BigDecimal(1000), BigDecimal.ZERO, BigDecimal.ZERO);

        Price result = calculateService.calculatePrice(door);

        assertEquals(0, result.getFinalPrice().compareTo(new BigDecimal("1200")));
    }
}
