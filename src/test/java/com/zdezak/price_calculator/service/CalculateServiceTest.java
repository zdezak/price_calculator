package com.zdezak.price_calculator.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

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
import com.zdezak.price_calculator.domain.exception.InvalidSizeException;
import com.zdezak.price_calculator.domain.value.Door;
import com.zdezak.price_calculator.repository.ColorRepository;
import com.zdezak.price_calculator.repository.GlassRepository;
import com.zdezak.price_calculator.repository.ModelRepository;
import com.zdezak.price_calculator.repository.SizeRepository;

@ExtendWith(MockitoExtension.class)
public class CalculateServiceTest {
    @Mock
    ModelRepository modelRepository;
    @Mock
    GlassRepository glassRepository;
    @Mock
    ColorRepository colorRepository;
    @Mock
    SizeRepository sizeRepository;

    @InjectMocks
    private CalculateService calculateService;

    private void stubRepositories(int basePrice, int colorSurcharge, int glassSurcharge) {
        Model model = new Model();
        model.setBasePrice(basePrice);
        Color color = new Color();
        color.setSurchargeValue(colorSurcharge);
        Glass glass = new Glass();
        glass.setSurchargeValue(glassSurcharge);
        when(modelRepository.getReferenceById(1L)).thenReturn(model);
        when(colorRepository.getReferenceById(1L)).thenReturn(color);
        when(glassRepository.getReferenceById(1L)).thenReturn(glass);
    }

    @ParameterizedTest
    @CsvSource({ "2000,400", "2000,600", "2000,700", "2000,800" })
    void shouldReturnBasePriceOnly_whenSizeIsStandard(int height, int width) {
        Door door = new Door(1L, 1L, 1L, height, width);

        stubRepositories(1000, 0, 0);

        String result = calculateService.calculatePrice(door);

        assertEquals("(1000+0+0+0) X 100% = 1000", result);
    }

    @Test
    void shouldAdd300Surcharge_whenWidth900() {
        Door door = new Door(1L, 1L, 1L, 2000, 900);

        stubRepositories(1000, 0, 0);

        String result = calculateService.calculatePrice(door);

        assertEquals("(1000+0+0+300) X 100% = 1300", result);
    }

    @Test
    void shouldApply20Percent_whenWidthIsNotStandardAndHeightIs2000() {
        Door door = new Door(1L, 1L, 1L, 2000, 500);

        stubRepositories(1000, 0, 0);

        String result = calculateService.calculatePrice(door);

        assertEquals("(1000+0+0+0) X 120% = 1200", result);
    }

    @Test
    void shouldApply20PercentAnd300Surcharge_whenHeightIs1900AndWidthIs900() {
        Door door = new Door(1L, 1L, 1L, 1900, 900);

        stubRepositories(1000, 0, 0);

        String result = calculateService.calculatePrice(door);

        assertEquals("(1000+0+0+300) X 120% = 1560", result);
    }

    @Test
    void shouldApply30PercentAnd300Surcharge_whenHeightIs2060AndWidthIs900() {
        Door door = new Door(1L, 1L, 1L, 2060, 900);

        stubRepositories(1000, 0, 0);

        String result = calculateService.calculatePrice(door);

        assertEquals("(1000+0+0+300) X 130% = 1690", result);
    }

    @Test
    void shouldApply30Percent_whenHeightIs2060() {
        Door door = new Door(1L, 1L, 1L, 2060, 800);

        stubRepositories(1000, 0, 0);

        String result = calculateService.calculatePrice(door);

        assertEquals("(1000+0+0+0) X 130% = 1300", result);
    }

    @Test
    void shouldThrowInvalidSizeException_whenHeightExceedsMax() {
        Door door = new Door(1L, 1L, 1L, 2500, 800);

        stubRepositories(1000, 0, 0);

        InvalidSizeException ex = assertThrows(InvalidSizeException.class,
                () -> calculateService.calculatePrice(door));
        assertTrue(ex.getMessage().contains("2500"));
    }

    @Test
    void shouldThrowInvalidSizeException_whenWidthExceedsMax() {
        Door door = new Door(1L, 1L, 1L, 2000, 1200);

        stubRepositories(1000, 0, 0);

        InvalidSizeException ex = assertThrows(InvalidSizeException.class,
                () -> calculateService.calculatePrice(door));
        assertTrue(ex.getMessage().contains("1200"));
    }

    @Test
    void shouldThrowInvalidSizeException_whenWidthBelowMin() {
        Door door = new Door(1L, 1L, 1L, 2060, 100);

        stubRepositories(1000, 0, 0);

        InvalidSizeException ex = assertThrows(InvalidSizeException.class,
                () -> calculateService.calculatePrice(door));
        assertTrue(ex.getMessage().contains("100"));
    }

    @Test
    void shouldApply20Percent_whenHeightIsLowNonStandard() {
        Door door = new Door(1L, 1L, 1L, 480, 800);

        stubRepositories(1000, 0, 0);

        String result = calculateService.calculatePrice(door);

        assertEquals("(1000+0+0+0) X 120% = 1200", result);
    }
}
