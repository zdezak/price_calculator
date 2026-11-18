package com.zdezak.price_calculator.domain.util.parsers;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import com.zdezak.price_calculator.domain.ModelType;
import com.zdezak.price_calculator.domain.exception.PriceImportException;
import com.zdezak.price_calculator.domain.util.parsers.dto.ParsedColor;
import com.zdezak.price_calculator.domain.util.parsers.dto.ParsedGlass;
import com.zdezak.price_calculator.domain.util.parsers.dto.ParsedModel;
import com.zdezak.price_calculator.domain.util.parsers.dto.ParsedModelColor;
import com.zdezak.price_calculator.domain.util.parsers.dto.ParsedModelGlass;
import com.zdezak.price_calculator.domain.util.parsers.dto.ParsedPrice;
import com.zdezak.price_calculator.domain.util.parsers.sheet.ColorSheetParser;
import com.zdezak.price_calculator.domain.util.parsers.sheet.GlassSheetParser;
import com.zdezak.price_calculator.domain.util.parsers.sheet.ModelColorMatrixParser;
import com.zdezak.price_calculator.domain.util.parsers.sheet.ModelGlassMatrixParser;
import com.zdezak.price_calculator.domain.util.parsers.sheet.ModelSheetParser;

@ExtendWith(MockitoExtension.class)
public class ExcelParserTest {

    @Mock
    private ModelSheetParser modelParser;
    @Mock
    private ColorSheetParser colorParser;
    @Mock
    private GlassSheetParser glassParser;
    @Mock
    private ModelColorMatrixParser colorSurchargeParser;
    @Mock
    private ModelGlassMatrixParser glassSurchargeParser;

    @InjectMocks
    private ExcelParser excelParser;

    @Test
    void shouldPassCorrectSheetToEachParser() throws IOException {
        byte[] bytes = buildWorkbook("Модели", "Цвета", "Стекла", "Наценка за цвет", "Наценка за стекло");

        when(modelParser.parse(any())).thenReturn(List.of());
        when(colorParser.parse(any())).thenReturn(List.of());
        when(glassParser.parse(any())).thenReturn(List.of());
        when(colorSurchargeParser.parse(any())).thenReturn(List.of());
        when(glassSurchargeParser.parse(any())).thenReturn(List.of());

        excelParser.parse(new ByteArrayInputStream(bytes));

        ArgumentCaptor<Sheet> captor = ArgumentCaptor.forClass(Sheet.class);

        verify(modelParser).parse(captor.capture());
        verify(colorParser).parse(captor.capture());
        verify(glassParser).parse(captor.capture());
        verify(colorSurchargeParser).parse(captor.capture());
        verify(glassSurchargeParser).parse(captor.capture());

        assertThat(captor.getAllValues())
                .extracting(Sheet::getSheetName)
                .containsExactly("Модели", "Цвета", "Стекла", "Наценка за цвет", "Наценка за стекло");
    }

    @Test
    void shouldAssembleParsedPriceFromParserResults() throws IOException {
        byte[] bytes = buildWorkbook("Модели", "Цвета", "Стекла", "Наценка за цвет", "Наценка за стекло");
        ParsedModel model = new ParsedModel("Х", ModelType.NONE, new BigDecimal("1000"));
        ParsedColor color = new ParsedColor("Бетон светлый");
        ParsedGlass glass = new ParsedGlass("Нет", ModelType.NONE);
        ParsedModelColor modelColor = new ParsedModelColor("Х", "Бетон светлый", BigDecimal.ZERO);
        ParsedModelGlass modelGlass = new ParsedModelGlass("Х", "Нет", BigDecimal.ZERO);

        when(modelParser.parse(any())).thenReturn(List.of(model));
        when(colorParser.parse(any())).thenReturn(List.of(color));
        when(glassParser.parse(any())).thenReturn(List.of(glass));
        when(colorSurchargeParser.parse(any())).thenReturn(List.of(modelColor));
        when(glassSurchargeParser.parse(any())).thenReturn(List.of(modelGlass));

        ParsedPrice result = excelParser.parse(new ByteArrayInputStream(bytes));

        assertThat(result.getModels()).containsExactly(model);
        assertThat(result.getColors()).containsExactly(color);
        assertThat(result.getGlasses()).containsExactly(glass);
        assertThat(result.getColorSurcharges()).containsExactly(modelColor);
        assertThat(result.getGlassSurcharges()).containsExactly(modelGlass);
    }

    @Test
    void shouldThrow_whenSheetMissing() throws IOException {
        byte[] bytes = buildWorkbook("Модели", "Стекла", "Наценка за цвет", "Наценка за стекло");

        assertThatExceptionOfType(PriceImportException.class)
                .isThrownBy(() -> excelParser.parse(new ByteArrayInputStream(bytes)))
                .withMessageContaining("Цвета");
    }

    private byte[] buildWorkbook(String... sheetNames) throws IOException {
        try (Workbook book = new XSSFWorkbook();
                ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            for (String name : sheetNames) {
                book.createSheet(name);
            }
            book.write(out);
            return out.toByteArray();
        }

    }
}
