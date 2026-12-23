package com.zdezak.price_calculator.domain.util.parsers.sheet;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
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
import com.zdezak.price_calculator.domain.util.parsers.CellReader;
import com.zdezak.price_calculator.domain.util.parsers.dto.ParsedGlass;
import com.zdezak.price_calculator.domain.util.parsers.dto.ParsedModel;
import com.zdezak.price_calculator.domain.util.parsers.dto.ParsedModelGlass;
import com.zdezak.price_calculator.domain.util.parsers.headers.ModelGlassHeaders;

public class ModelGlassMatrixParserTest {
    private ModelGlassMatrixParser parser = new ModelGlassMatrixParser();
    private Workbook book;

    @AfterEach
    void tearDown() throws IOException {
        if (book != null)
            book.close();
    }

    @Test
    void shouldReturnOneModelGlass() {
        ParsedModel model = new ParsedModel("Х", ModelType.NONE, new BigDecimal(1000));
        ParsedGlass glass = new ParsedGlass("Нет", ModelType.NONE);
        BigDecimal surcharge = BigDecimal.valueOf(100);
        Sheet sheet = buildSheet(List.of(model), List.of(glass), surcharge);

        List<ParsedModelGlass> result = parser.parse(sheet);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().modelName()).isEqualTo(model.name());
        assertThat(result.getFirst().glassName()).isEqualTo(glass.name());
        assertThat(result.getFirst().surcharge()).isEqualByComparingTo(surcharge);
    }

    @Test
    void shouldThrow_whenSheetIsEmpty() {
        ParsedGlass glass = new ParsedGlass("Нет", ModelType.NONE);
        BigDecimal surcharge = BigDecimal.valueOf(100);
        Sheet sheet = buildSheet(List.of(), List.of(glass), surcharge);

        assertThatExceptionOfType(PriceImportException.class)
                .isThrownBy(() -> parser.parse(sheet))
                .withMessageContaining("Наценка за стекло")
                .withMessageContaining("таблица пустая");
    }

    @Test
    void shouldThrow_whenNoHeader() {
        book = new XSSFWorkbook();
        Sheet sheet = book.createSheet("Наценка за стекло");
        sheet.createRow(0).createCell(ModelGlassHeaders.MODEL.cellNumber()).setCellValue("WRONG");

        assertThatExceptionOfType(PriceImportException.class)
                .isThrownBy(() -> parser.parse(sheet))
                .withMessageContaining("Наценка за стекло");

    }

    @Test
    void shouldThrow_whenHeaderIncorrect() {
        book = new XSSFWorkbook();
        Sheet sheet = book.createSheet("Наценка за стекло");
        sheet.createRow(0).createCell(ModelGlassHeaders.MODEL.cellNumber()).setCellValue("WRONG");

        assertThatExceptionOfType(PriceImportException.class)
                .isThrownBy(() -> parser.parse(sheet))
                .withMessageContaining("Наценка за стекло")
                .withMessageContaining("1")
                .withMessageContaining("Модель");

    }

    @Test
    void shouldThrow_whenGlassesIsEmpty() {
        ParsedModel model = new ParsedModel("Х", ModelType.NONE, new BigDecimal(1000));
        BigDecimal surcharge = BigDecimal.valueOf(100);
        Sheet sheet = buildSheet(List.of(model), List.of(), surcharge);
        assertThatExceptionOfType(PriceImportException.class)
                .isThrownBy(() -> parser.parse(sheet))
                .withMessageContaining("Наценка за стекло")
                .withMessageContaining("2")
                .withMessageContaining("стекол");
    }

    @Test
    void shouldThrow_whenBlankRowInMiddle() {
        ParsedModel model = new ParsedModel("Х", ModelType.NONE, new BigDecimal(1000));
        ParsedGlass glass = new ParsedGlass("Нет", ModelType.NONE);
        BigDecimal surcharge = BigDecimal.valueOf(100);
        Sheet sheet = buildSheet(List.of(model), List.of(glass), surcharge);
        sheet.createRow(2); // intentionally empty row between data rows
        Row row = sheet.createRow(3);
        row.createCell(0).setCellValue(model.name());
        row.createCell(1).setCellValue(surcharge.doubleValue());

        assertThatExceptionOfType(PriceImportException.class)
                .isThrownBy(() -> parser.parse(sheet))
                .withMessageContaining("Наценка за стекло")
                .withMessageContaining("4")
                .withMessageContaining("Исправьте файл или удалите лишние строки");
    }

    @Test
    void shouldThrow_whenBlankCellInHeaders() {
        ParsedModel model = new ParsedModel("Х", ModelType.NONE, new BigDecimal(1000));
        ParsedGlass glass = new ParsedGlass("Нет", ModelType.NONE);
        BigDecimal surcharge = BigDecimal.valueOf(100);
        Sheet sheet = buildSheet(List.of(model), List.of(glass), surcharge);
        Row headers = sheet.getRow(0);
        headers.createCell(2);
        headers.createCell(3).setCellValue("Сатин");

        assertThatExceptionOfType(PriceImportException.class)
                .isThrownBy(() -> parser.parse(sheet))
                .withMessageContaining("Наценка за стекло")
                .withMessageContaining("4")
                .withMessageContaining("Исправьте файл или удалите лишние столбцы");
    }

    @Test
    void shouldIgnoreTrailingBlankRows() {
        ParsedModel model = new ParsedModel("Х", ModelType.NONE, new BigDecimal("1000"));
        ParsedGlass glass = new ParsedGlass("Нет", ModelType.NONE);
        BigDecimal surcharge = BigDecimal.valueOf(100);
        Sheet sheet = buildSheet(List.of(model), List.of(glass), surcharge);
        sheet.createRow(2);
        sheet.createRow(3);
        sheet.createRow(4);
        List<ParsedModelGlass> result = parser.parse(sheet);
        assertThat(result).hasSize(1);
    }

    @Test
    void shouldThrow_whenNullCellInMiddleOfHeaders() {
        book = new XSSFWorkbook();
        Sheet sheet = book.createSheet("Наценка за стекло");
        Row headers = sheet.createRow(0);
        headers.createCell(ModelGlassHeaders.MODEL.cellNumber()).setCellValue(ModelGlassHeaders.MODEL.title());
        headers.createCell(1).setCellValue("Сатин");
        // ячейку 2 не создаём — она будет null
        headers.createCell(10).setCellValue("Графит");
        // добавляем строку с данными, чтобы не упасть на "Table is empty"
        Row data = sheet.createRow(1);
        data.createCell(0).setCellValue("Х");
        data.createCell(1).setCellValue(0);
        data.createCell(2).setCellValue(0);
        data.createCell(3).setCellValue(0);

        assertThatExceptionOfType(PriceImportException.class)
                .isThrownBy(() -> parser.parse(sheet))
                .withMessageContaining("Наценка за стекло")
                .withMessageContaining("11")
                .withMessageContaining("Исправьте файл или удалите лишние столбцы");
    }

    @Test
    void shouldParseUsedPairsFromRealFile() throws IOException {
        InputStream inputStream = getClass().getClassLoader().getResourceAsStream("price-import-sample.xlsx");
        book = WorkbookFactory.create(inputStream);
        Sheet sheet = book.getSheet("Наценка за стекло");
        List<ParsedModelGlass> result = parser.parse(sheet);
        assertThat(result)
                .extracting(ParsedModelGlass::modelName, ParsedModelGlass::glassName)
                .contains(
                        tuple("Х", "Нет"),
                        tuple("3Х", "Сатин"),
                        tuple("3Х", "Сатин Бронза"),
                        tuple("4Х", "Графит"),
                        tuple("4Х", "Лакобель черный"))
                .doesNotContain(tuple("Х", "Сатин"));
    }

    private Sheet buildSheet(List<ParsedModel> models, List<ParsedGlass> glasses, BigDecimal surcharge) {
        book = new XSSFWorkbook();
        Sheet sheet = book.createSheet("Наценка за стекло");
        int rowNumber = 0;
        int headerNumber = 0;

        Row headers = sheet.createRow(headerNumber);
        headers.createCell(ModelGlassHeaders.MODEL.cellNumber()).setCellValue(ModelGlassHeaders.MODEL.title());
        if (glasses.isEmpty()) {
            return sheet;
        }
        headerNumber++;
        for (ParsedGlass glass : glasses) {
            headers.createCell(headerNumber).setCellValue(glass.name());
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
            row.createCell(ModelGlassHeaders.MODEL.cellNumber()).setCellValue(model.name());
            for (ParsedGlass glass : glasses) {
                if (glass.modelType().equals(model.type())) {
                    row.createCell(headerNumber).setCellValue(surcharge.doubleValue());
                } else {
                    row.createCell(headerNumber).setCellValue(CellReader.MARKER);
                }
                headerNumber++;
            }
        }
        return sheet;
    }

}
