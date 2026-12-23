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
import com.zdezak.price_calculator.domain.util.parsers.headers.ColorHeaders;

public class ColorSheetParserTest {
    private ColorSheetParser parser = new ColorSheetParser();
    private Workbook book;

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
                .withMessageContaining("Цвета")
                .withMessageContaining("таблица пустая");
    }

    @Test
    void shouldThrow_whenNoHeaders() {
        book = new XSSFWorkbook();
        Sheet sheet = book.createSheet("Цвета");

        assertThatExceptionOfType(PriceImportException.class)
                .isThrownBy(() -> parser.parse(sheet))
                .withMessageContaining("Цвета");
    }

    @Test
    void shouldThrow_whenHeadersIncorrect() {
        book = new XSSFWorkbook();
        Sheet sheet = book.createSheet("Цвета");
        Row header = sheet.createRow(0);
        header.createCell(ColorHeaders.NAME.cellNumber()).setCellValue("НЕПРАВИЛЬНО");

        assertThatExceptionOfType(PriceImportException.class)
                .isThrownBy(() -> parser.parse(sheet))
                .withMessageContaining("Цвета")
                .withMessageContaining("Название");
    }

    @Test
    void shouldThrow_whenBlankRowInMiddle() {
        book = new XSSFWorkbook();
        Sheet sheet = book.createSheet("Цвета");
        Row header = sheet.createRow(0);
        header.createCell(ColorHeaders.NAME.cellNumber()).setCellValue(ColorHeaders.NAME.title());
        sheet.createRow(1).createCell(ColorHeaders.NAME.cellNumber()).setCellValue("name1");
        sheet.createRow(2).createCell(ColorHeaders.NAME.cellNumber()).setCellValue("name2");
        sheet.createRow(3); // intentionally empty row between data rows
        sheet.createRow(4).createCell(ColorHeaders.NAME.cellNumber()).setCellValue("name4");

        assertThatExceptionOfType(PriceImportException.class)
                .isThrownBy(() -> parser.parse(sheet))
                .withMessageContaining("Цвета")
                .withMessageContaining("5")
                .withMessageContaining("Исправьте файл или удалите лишние строки");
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
        Sheet sheet = book.createSheet("Цвета");

        int rowNumber = 0;
        Row header = sheet.createRow(rowNumber);
        header.createCell(ColorHeaders.NAME.cellNumber()).setCellValue(ColorHeaders.NAME.title());

        if (colors.isEmpty()) {
            return sheet;
        }

        for (ParsedColor color : colors) {
            rowNumber = rowNumber + 1;
            Row row = sheet.createRow(rowNumber);
            row.createCell(ColorHeaders.NAME.cellNumber()).setCellValue(color.name());
        }

        return sheet;
    }
}
