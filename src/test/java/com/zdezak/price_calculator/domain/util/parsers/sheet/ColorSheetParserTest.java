package com.zdezak.price_calculator.domain.util.parsers.sheet;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import com.zdezak.price_calculator.domain.exception.PriceImportException;
import com.zdezak.price_calculator.domain.util.parsers.dto.ParsedColor;

public class ColorSheetParserTest {
    ColorSheetParser parser = new ColorSheetParser();
    Workbook book;
    static final int NAME_CELL_NUMBER = 0;

    @AfterEach
    void tearDown() throws IOException {
        if (book != null)
            book.close();
    }

    @Test
    void shouldReturnOneColor() {
        ParsedColor color = new ParsedColor("Санторини белый");
        Sheet sheet = buildSheet(List.of(color));

        List<ParsedColor> result = parser.parse(sheet);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().name()).isEqualTo(color.name());
    }

    @Test
    void shouldReturn3Colors() {
        List<ParsedColor> colors = List.of(
                new ParsedColor("Санторини белый"),
                new ParsedColor("Санторини серый"),
                new ParsedColor("Бетон серый"));
        Sheet sheet = buildSheet(colors);

        List<ParsedColor> result = parser.parse(sheet);

        assertThat(result)
                .hasSize(3)
                .extracting(ParsedColor::name)
                .containsExactly("Санторини белый", "Санторини серый", "Бетон серый");
    }

    @Test
    void shouldThrow_whenSheetIsEmpty() {
        List<ParsedColor> colors = List.of();
        Sheet sheet = buildSheet(colors);

        assertThatExceptionOfType(PriceImportException.class)
                .isThrownBy(() -> parser.parse(sheet))
                .withMessageContaining("empty");
    }

    @Test
    void shouldThrow_whenHeadersIncorrect() {
        book = new XSSFWorkbook();
        Sheet sheet = book.createSheet();

        assertThatExceptionOfType(PriceImportException.class)
                .isThrownBy(() -> parser.parse(sheet))
                .withMessageContaining("Invalid headers");
    }

    @Test
    void shouldThrow_whenBlankRowInMiddle() {
        book = new XSSFWorkbook();
        Sheet sheet = book.createSheet();
        Row header = sheet.createRow(0);
        header.createCell(0).setCellValue("Название");
        sheet.createRow(1).createCell(0).setCellValue("name1");
        sheet.createRow(2).createCell(0).setCellValue("name2");
        sheet.createRow(3);
        sheet.createRow(4).createCell(0).setCellValue("name4");

        assertThatExceptionOfType(PriceImportException.class)
                .isThrownBy(() -> parser.parse(sheet))
                .withMessageContaining("Fix the file or remove trailing rows");
    }

    @Test
    void shouldIgnoreTrailingBlankRows() {
        List<ParsedColor> colors = new ArrayList<>();
        for (int number = 1; number <= 4; number++) {
            ParsedColor color = new ParsedColor("name" + number);
            colors.add(color);
        }

        Sheet sheet = buildSheet(colors);
        for (int i = 5; i < 10; i++) {
            sheet.createRow(i);
        }
        List<ParsedColor> result = parser.parse(sheet);
        assertThat(result).hasSize(4);
    }

    @Test
    void shouldReturn4Colors() throws IOException {
        InputStream inputStream = getClass().getClassLoader().getResourceAsStream("price-import-sample.xlsx");
        book = WorkbookFactory.create(inputStream);
        Sheet sheet = book.getSheet("Цвета");

        List<ParsedColor> result = parser.parse(sheet);

        assertThat(result)
                .hasSize(4)
                .extracting(ParsedColor::name)
                .containsExactly("Бетон светлый", "Санторини белый", "Санторини серый", "Ясень белый");
    }

    private Sheet buildSheet(List<ParsedColor> colors) {
        book = new XSSFWorkbook();
        Sheet sheet = book.createSheet();

        int rowNumber = 0;
        Row header = sheet.createRow(rowNumber);
        header.createCell(0).setCellValue("Название");

        if (colors.isEmpty()) {
            return sheet;
        }

        for (ParsedColor color : colors) {
            rowNumber = rowNumber + 1;
            Row row = sheet.createRow(rowNumber);
            row.createCell(NAME_CELL_NUMBER).setCellValue(color.name());
        }

        return sheet;
    }
}
