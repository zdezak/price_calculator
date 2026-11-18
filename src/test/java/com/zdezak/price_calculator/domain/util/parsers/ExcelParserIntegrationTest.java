package com.zdezak.price_calculator.domain.util.parsers;

import org.junit.jupiter.api.Test;

import com.zdezak.price_calculator.domain.util.parsers.dto.ParsedModelColor;
import com.zdezak.price_calculator.domain.util.parsers.dto.ParsedModelGlass;
import com.zdezak.price_calculator.domain.util.parsers.dto.ParsedPrice;
import com.zdezak.price_calculator.domain.util.parsers.sheet.ColorSheetParser;
import com.zdezak.price_calculator.domain.util.parsers.sheet.GlassSheetParser;
import com.zdezak.price_calculator.domain.util.parsers.sheet.ModelColorMatrixParser;
import com.zdezak.price_calculator.domain.util.parsers.sheet.ModelGlassMatrixParser;
import com.zdezak.price_calculator.domain.util.parsers.sheet.ModelSheetParser;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;

public class ExcelParserIntegrationTest {
    private static final BigDecimal ZERO = new BigDecimal("0.00");
    private static final BigDecimal THREE_HUNDRED = new BigDecimal("300.00");

    private ModelSheetParser modelParser = new ModelSheetParser();
    private ColorSheetParser colorParser = new ColorSheetParser();
    private GlassSheetParser glassParser = new GlassSheetParser();
    private ModelColorMatrixParser modelColorMatrixParser = new ModelColorMatrixParser();
    private ModelGlassMatrixParser modelGlassMatrixParser = new ModelGlassMatrixParser();

    private ExcelParser excelParser = new ExcelParser(modelParser, colorParser, glassParser, modelColorMatrixParser,
            modelGlassMatrixParser);

    @Test
    void shouldParseRealFile() throws IOException {
        try (InputStream in = getClass().getClassLoader()
                .getResourceAsStream("price-import-sample.xlsx")) {

            assertThat(in).as("test file must exist in resources").isNotNull();

            ParsedPrice result = excelParser.parse(in);

            assertThat(result.getModels()).hasSize(4);
            assertThat(result.getColors()).hasSize(4);
            assertThat(result.getGlasses()).hasSize(4);
            assertThat(result.getColorSurcharges())
                    .extracting(ParsedModelColor::modelName, ParsedModelColor::colorName, ParsedModelColor::surcharge)
                    .contains(
                            tuple("Х", "Бетон светлый", ZERO),
                            tuple("Х", "Моно керамика", THREE_HUNDRED),
                            tuple("3Х", "Бетон светлый", ZERO),
                            tuple("3Х", "Моно керамика", THREE_HUNDRED),
                            tuple("Ф8", "Бетон светлый", ZERO),
                            tuple("Ф8", "Моно керамика", ZERO));

            assertThat(result.getGlassSurcharges())
                    .extracting(ParsedModelGlass::modelName, ParsedModelGlass::glassName)
                    .contains(
                            tuple("Х", "Нет"),
                            tuple("3Х", "Сатин"),
                            tuple("3Х", "Сатин Бронза"),
                            tuple("4Х", "Графит"),
                            tuple("4Х", "Лакобель черный"))
                    .doesNotContain(tuple("Х", "Сатин"));
        }
    }
}
