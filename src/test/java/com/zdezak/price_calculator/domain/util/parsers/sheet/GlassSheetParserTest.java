package com.zdezak.price_calculator.domain.util.parsers.sheet;

import java.io.IOException;
import java.io.InputStream;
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

import com.zdezak.price_calculator.domain.ModelType;
import com.zdezak.price_calculator.domain.exception.PriceImportException;
import com.zdezak.price_calculator.domain.util.parsers.dto.ParsedGlass;
import com.zdezak.price_calculator.domain.util.parsers.headers.GlassHeaders;

public class GlassSheetParserTest {
    private GlassSheetParser parser = new GlassSheetParser();
    private Workbook book;

    @AfterEach
    void tearDown() throws IOException {
        if (book != null) {
            book.close();
        }
    }

    @Test
    void shouldReturnOneGlass() {
        ParsedGlass glass = new ParsedGlass("Сатин", ModelType.GLASS);
        Sheet sheet = buildSheet(List.of(glass));

        List<ParsedGlass> result = parser.parse(sheet);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().name()).isEqualTo(glass.name());
    }

    @Test
    void shouldReturn3Glasses() {
        List<ParsedGlass> glasses = List.of(
                new ParsedGlass("Сатин", ModelType.GLASS),
                new ParsedGlass("Сатин бронза", ModelType.GLASS),
                new ParsedGlass("Нет", ModelType.NONE));
        Sheet sheet = buildSheet(glasses);

        List<ParsedGlass> result = parser.parse(sheet);

        assertThat(result)
                .hasSize(3)
                .extracting(ParsedGlass::name)
                .containsExactly("Сатин", "Сатин бронза", "Нет");
    }

    @Test
    void shouldThrow_whenSheetIsEmpty() {
        List<ParsedGlass> glasses = List.of();
        Sheet sheet = buildSheet(glasses);

        assertThatExceptionOfType(PriceImportException.class)
                .isThrownBy(() -> parser.parse(sheet))
                .withMessageContaining("Стекла")
                .withMessageContaining("таблица пустая");
    }

    @Test
    void shouldThrow_whenNoHeaders() {
        book = new XSSFWorkbook();
        Sheet sheet = book.createSheet("Стекла");

        assertThatExceptionOfType(PriceImportException.class)
                .isThrownBy(() -> parser.parse(sheet))
                .withMessageContaining("Стекла");
    }

    @Test
    void shouldThrow_whenHeaderNameIncorrect() {
        book = new XSSFWorkbook();
        Sheet sheet = book.createSheet("Стекла");
        Row headers = sheet.createRow(0);
        headers.createCell(GlassHeaders.NAME.cellNumber()).setCellValue("НЕПРАВИЛЬНО");
        headers.createCell(GlassHeaders.TYPE.cellNumber()).setCellValue(GlassHeaders.TYPE.title());

        assertThatExceptionOfType(PriceImportException.class)
                .isThrownBy(() -> parser.parse(sheet))
                .withMessageContaining("Стекла")
                .withMessageContaining("1")
                .withMessageContaining("Название");
    }

    @Test
    void shouldThrow_whenHeaderTypeIncorrect() {
        book = new XSSFWorkbook();
        Sheet sheet = book.createSheet("Стекла");
        Row headers = sheet.createRow(0);
        headers.createCell(GlassHeaders.NAME.cellNumber()).setCellValue(GlassHeaders.NAME.title());
        headers.createCell(GlassHeaders.TYPE.cellNumber()).setCellValue("НЕПРАВИЛЬНО");

        assertThatExceptionOfType(PriceImportException.class)
                .isThrownBy(() -> parser.parse(sheet))
                .withMessageContaining("Стекла")
                .withMessageContaining("2")
                .withMessageContaining("Тип модели");
    }

    @Test
    void shouldThrow_whenBlankRowInMiddle() {
        List<ParsedGlass> glasses = List.of(
                new ParsedGlass("Сатин", ModelType.GLASS),
                new ParsedGlass("Сатин бронза", ModelType.GLASS));
        Sheet sheet = buildSheet(glasses);
        sheet.createRow(3); // intentionally empty row between data rows
        Row row = sheet.createRow(4);
        row.createCell(GlassHeaders.NAME.cellNumber()).setCellValue("Нет");
        row.createCell(GlassHeaders.TYPE.cellNumber()).setCellValue(ModelType.NONE.name());

        assertThatExceptionOfType(PriceImportException.class)
                .isThrownBy(() -> parser.parse(sheet))
                .withMessageContaining("Стекла")
                .withMessageContaining("5")
                .withMessageContaining("Исправьте файл или удалите лишние строки");
    }

    @Test
    void shouldIgnoreTrailingBlankRows() {
        List<ParsedGlass> glasses = List.of(
                new ParsedGlass("Сатин", ModelType.GLASS),
                new ParsedGlass("Сатин бронза", ModelType.GLASS),
                new ParsedGlass("Нет", ModelType.NONE));
        Sheet sheet = buildSheet(glasses);

        for (int i = 4; i <= 10; i++) {
            sheet.createRow(i);
        }

        List<ParsedGlass> result = parser.parse(sheet);

        assertThat(result).hasSize(3);
    }

    @Test
    void shouldReturn4Glasses() throws IOException {

        InputStream inputStream = getClass().getClassLoader().getResourceAsStream("price-import-sample.xlsx");
        book = WorkbookFactory.create(inputStream);
        Sheet sheet = book.getSheet("Стекла");

        List<ParsedGlass> result = parser.parse(sheet);

        assertThat(result)
                .hasSize(4)
                .extracting(ParsedGlass::name)
                .containsExactly("Нет", "Сатин", "Лакобель черный", "Зеркало");
    }

    private Sheet buildSheet(List<ParsedGlass> glasses) {
        book = new XSSFWorkbook();
        Sheet sheet = book.createSheet("Стекла");
        int rowNumber = 0;
        Row headers = sheet.createRow(rowNumber);
        headers.createCell(GlassHeaders.NAME.cellNumber()).setCellValue(GlassHeaders.NAME.title());
        headers.createCell(GlassHeaders.TYPE.cellNumber()).setCellValue(GlassHeaders.TYPE.title());

        if (glasses.isEmpty()) {
            return sheet;
        }

        for (ParsedGlass glass : glasses) {
            rowNumber++;
            Row row = sheet.createRow(rowNumber);
            row.createCell(GlassHeaders.NAME.cellNumber()).setCellValue(glass.name());
            row.createCell(GlassHeaders.TYPE.cellNumber()).setCellValue(glass.modelType().name());
        }

        return sheet;
    }

}
