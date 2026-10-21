package com.zdezak.price_calculator.domain.util.parsers.sheet;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
<<<<<<< HEAD
=======
import java.math.RoundingMode;
>>>>>>> 6f9c6b4036068444a3b02024ae6f9db77e759162
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.tuple;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import com.zdezak.price_calculator.domain.ModelType;
import com.zdezak.price_calculator.domain.exception.PriceImportException;
import com.zdezak.price_calculator.domain.util.parsers.dto.ParsedColor;
import com.zdezak.price_calculator.domain.util.parsers.dto.ParsedModel;
import com.zdezak.price_calculator.domain.util.parsers.dto.ParsedModelColor;
import com.zdezak.price_calculator.domain.util.parsers.headers.ModelColorHeaders;

public class ModelColorMatrixParserTest {
    ModelColorMatrixParser parser = new ModelColorMatrixParser();
    Workbook book;
    private static final BigDecimal ZERO = new BigDecimal("0.00");
    private static final BigDecimal THREE_HUNDRED = new BigDecimal("300.00");

    @AfterEach
    void tearDown() throws IOException {
        if (book != null) {
            book.close();
        }
    }

    @Test
    void shouldReturnOneModelColor() {
        ParsedModel model = new ParsedModel("Х", ModelType.NONE, new BigDecimal(1000));
        ParsedColor color = new ParsedColor("Бетон серый");
        BigDecimal surcharge = BigDecimal.valueOf(100);
        Sheet sheet = buildSheet(List.of(model), List.of(color), surcharge);

        List<ParsedModelColor> result = parser.parse(sheet);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().modelName()).isEqualTo(model.name());
        assertThat(result.getFirst().colorName()).isEqualTo(color.name());
        assertThat(result.getFirst().surcharge()).isEqualByComparingTo(surcharge);

    }

    @Test
    void shouldThrow_whenSheetIsEmpty() {
        ParsedColor color = new ParsedColor("Бетон серый");
        BigDecimal surcharge = BigDecimal.valueOf(100);
        Sheet sheet = buildSheet(List.of(), List.of(color), surcharge);
        assertThatExceptionOfType(PriceImportException.class)
                .isThrownBy(() -> parser.parse(sheet))
                .withMessageContaining("Table is empty in color surcharge sheet");
    }

    @Test
    void shouldThrow_whenHeaderIncorrect() {
        book = new XSSFWorkbook();
        Sheet sheet = book.createSheet();
        sheet.createRow(0).createCell(ModelColorHeaders.MODEL.cellNumber()).setCellValue("WRONG");

        assertThatExceptionOfType(PriceImportException.class)
                .isThrownBy(() -> parser.parse(sheet))
                .withMessageContaining("Invalid header in color surcharge sheet (column 1)");
    }

    @Test
    void shouldThrow_whenColorsIsEmpty() {
        ParsedModel model = new ParsedModel("Х", ModelType.NONE, new BigDecimal(1000));
        BigDecimal surcharge = BigDecimal.valueOf(100);
        Sheet sheet = buildSheet(List.of(model), List.of(), surcharge);

        assertThatExceptionOfType(PriceImportException.class)
                .isThrownBy(() -> parser.parse(sheet))
                .withMessageContaining("Not found any color name in color surcharge sheet (column 2)");
    }

    @Test
    void shouldThrow_whenBlankRowInMiddle() {
        ParsedModel model = new ParsedModel("Х", ModelType.NONE, new BigDecimal(1000));
        ParsedColor color = new ParsedColor("Бетон серый");
        BigDecimal surcharge = BigDecimal.valueOf(100);
        Sheet sheet = buildSheet(List.of(model), List.of(color), surcharge);
        sheet.createRow(2); // intentionally empty row between data rows
        Row row = sheet.createRow(3);
        row.createCell(0).setCellValue(model.name());
        row.createCell(1).setCellValue(surcharge.doubleValue());

        assertThatExceptionOfType(PriceImportException.class)
                .isThrownBy(() -> parser.parse(sheet))
                .withMessageContaining(
                        "Blank row at line 4 followed by data. Fix the file or remove trailing rows in color surcharge sheet.");
    }

    @Test
    void shouldThrow_whenBlankCellInHeaders() {
        ParsedModel model = new ParsedModel("Х", ModelType.NONE, new BigDecimal(1000));
        ParsedColor color = new ParsedColor("Бетон серый");
        BigDecimal surcharge = BigDecimal.valueOf(100);
        Sheet sheet = buildSheet(List.of(model), List.of(color), surcharge);
        Row headers = sheet.getRow(0);
        headers.createCell(2);
        headers.createCell(3).setCellValue("Бетон светлый");

        assertThatExceptionOfType(PriceImportException.class)
                .isThrownBy(() -> parser.parse(sheet))
                .withMessageContaining(
                        "Data found at position 4 after a blank column. Fix the file or remove trailing columns.");
    }

    @Test
    void shouldIgnoreTrailingBlankRows() {
        ParsedModel model = new ParsedModel("Х", ModelType.NONE, new BigDecimal(1000));
        ParsedColor color = new ParsedColor("Бетон серый");
        BigDecimal surcharge = BigDecimal.valueOf(100);
        Sheet sheet = buildSheet(List.of(model), List.of(color), surcharge);
        sheet.createRow(2);
        sheet.createRow(3);
        sheet.createRow(4);
        sheet.createRow(5);

        List<ParsedModelColor> result = parser.parse(sheet);

        assertThat(result).hasSize(1);
    }

    @Test
    void shouldThrow_whenNullCellInMiddleOfHeaders() {
        book = new XSSFWorkbook();
        Sheet sheet = book.createSheet();
        Row headers = sheet.createRow(0);
        headers.createCell(ModelColorHeaders.MODEL.cellNumber()).setCellValue(ModelColorHeaders.MODEL.title());
        headers.createCell(1).setCellValue("Бетон серый");
        // ячейку 2 не создаём — она будет null
        headers.createCell(10).setCellValue("Бетон светлый");

        // добавляем строку с данными, чтобы не упасть на "Table is empty"
        Row data = sheet.createRow(1);
        data.createCell(0).setCellValue("Х");
        data.createCell(1).setCellValue(0);
        data.createCell(2).setCellValue(0);
        data.createCell(3).setCellValue(0);

        assertThatExceptionOfType(PriceImportException.class)
                .isThrownBy(() -> parser.parse(sheet))
                .withMessageContaining(
                        "Data found at position 11 after a blank column. Fix the file or remove trailing columns.");
    }

    @Test
    void shouldParseUsedPairsFromRealFile() throws IOException {
        InputStream inputStream = getClass().getClassLoader().getResourceAsStream("price-import-sample.xlsx");
        book = WorkbookFactory.create(inputStream);
        Sheet sheet = book.getSheet("Наценка за цвет");

        List<ParsedModelColor> result = parser.parse(sheet);

        assertThat(result)
                .extracting(ParsedModelColor::modelName, ParsedModelColor::colorName, ParsedModelColor::surcharge)
                .contains(
                        tuple("Х", "Бетон светлый", ZERO),
                        tuple("Х", "Моно керамика", THREE_HUNDRED),
                        tuple("3Х", "Бетон светлый", ZERO),
                        tuple("3Х", "Моно керамика", THREE_HUNDRED),
                        tuple("Ф1К", "Бетон светлый", ZERO),
                        tuple("Ф1К", "Моно керамика", ZERO));

    }

    private Sheet buildSheet(List<ParsedModel> models, List<ParsedColor> colors, BigDecimal surcharge) {
        book = new XSSFWorkbook();
        Sheet sheet = book.createSheet();
        int rowNumber = 0;
        int headerNumber = 0;

        Row headers = sheet.createRow(headerNumber);
        headers.createCell(ModelColorHeaders.MODEL.cellNumber()).setCellValue(ModelColorHeaders.MODEL.title());
        if (colors.isEmpty()) {
            return sheet;
        }

        headerNumber++;
        for (ParsedColor color : colors) {
            headers.createCell(headerNumber).setCellValue(color.name());
            headerNumber++;
        }

        if (models.isEmpty()) {
            return sheet;
        }

        headerNumber = 1;
        Row row;
        for (ParsedModel model : models) {
            rowNumber++;
            headerNumber = 1;
            row = sheet.createRow(rowNumber);
            row.createCell(ModelColorHeaders.MODEL.cellNumber()).setCellValue(model.name());
            for (; headerNumber <= colors.size(); headerNumber++) {
                row.createCell(headerNumber).setCellValue(surcharge.doubleValue());
            }
        }

        return sheet;
    }
}
