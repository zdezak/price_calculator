package com.zdezak.price_calculator.domain.util.parsers.sheet;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import com.zdezak.price_calculator.domain.ModelType;
import com.zdezak.price_calculator.domain.exception.PriceImportException;
import com.zdezak.price_calculator.domain.util.parsers.dto.ParsedModel;
import com.zdezak.price_calculator.domain.util.parsers.headers.ModelHeaders;

public class ModelSheetParserTest {

    private ModelSheetParser parser = new ModelSheetParser();
    private Workbook book;

    @AfterEach
    void tearDown() throws IOException {
        if (book != null)
            book.close();
    }

    @Test
    void shouldReturnOneModel() {
        ParsedModel model = new ParsedModel("Х", ModelType.NONE, new BigDecimal("1000"));
        Sheet sheet = buildSheet(List.of(model));

        List<ParsedModel> result = parser.parse(sheet);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().name()).isEqualTo(model.name());
        assertThat(result.getFirst().type()).isEqualTo(model.type());
        assertThat(result.getFirst().basePrice()).isEqualByComparingTo(model.basePrice());
    }

    @Test
    void shouldReturn3Models() {
        List<ParsedModel> models = new ArrayList<>();
        for (int number = 1; number <= 3; number++) {
            ParsedModel model = new ParsedModel("Х" + number, ModelType.NONE, new BigDecimal("1000"));
            models.add(model);
        }

        Sheet sheet = buildSheet(models);

        List<ParsedModel> result = parser.parse(sheet);

        assertThat(result)
                .hasSize(3)
                .extracting(ParsedModel::name)
                .containsExactly("Х1", "Х2", "Х3");
    }

    @Test
    void shouldThrow_whenSheetIsEmpty() {
        List<ParsedModel> models = new ArrayList<>();

        Sheet sheet = buildSheet(models);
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
    void shouldThrow_whenTypeIncorrect() {
        List<ParsedModel> models = new ArrayList<>();

        Sheet sheet = buildSheet(models);
        int rowNumber = 1;
        Row row = sheet.createRow(rowNumber);
        row.createCell(ModelHeaders.NAME.cellNumber()).setCellValue("Х");
        row.createCell(ModelHeaders.TYPE.cellNumber()).setCellValue("WRONG");
        row.createCell(ModelHeaders.BASE_PRICE.cellNumber()).setCellValue(1000);

        assertThatExceptionOfType(PriceImportException.class)
                .isThrownBy(() -> parser.parse(sheet))
                .withMessageContaining("Unknown " + ModelHeaders.TYPE.title());
    }

    @Test
    void shouldThrow_whenBlankRowInMiddle() {
        List<ParsedModel> models = new ArrayList<>();
        for (int number = 1; number <= 4; number++) {
            ParsedModel model = new ParsedModel("Х" + number, ModelType.NONE, new BigDecimal("1000"));
            models.add(model);
        }

        Sheet sheet = buildSheet(models);
        int rowNumber = 5;
        sheet.createRow(rowNumber); // intentionally empty row between data rows

        rowNumber++;
        Row row = sheet.createRow(rowNumber);
        row.createCell(ModelHeaders.NAME.cellNumber()).setCellValue("Х");
        row.createCell(ModelHeaders.TYPE.cellNumber()).setCellValue(ModelType.NONE.name());
        row.createCell(ModelHeaders.BASE_PRICE.cellNumber()).setCellValue(1000);

        assertThatExceptionOfType(PriceImportException.class)
                .isThrownBy(() -> parser.parse(sheet))
                .withMessageContaining("Fix the file or remove trailing rows");
    }

    @Test
    void shouldIgnoreTrailingBlankRows() {
        List<ParsedModel> models = new ArrayList<>();
        for (int number = 1; number <= 4; number++) {
            ParsedModel model = new ParsedModel("Х" + number, ModelType.NONE, new BigDecimal("1000"));
            models.add(model);
        }

        Sheet sheet = buildSheet(models);
        for (int i = 5; i < 10; i++) {
            sheet.createRow(i);
        }
        List<ParsedModel> result = parser.parse(sheet);
        assertThat(result).hasSize(4);

    }

    @Test
    void shouldReturn4Models() throws IOException {
        InputStream inputStream = getClass().getClassLoader().getResourceAsStream("price-import-sample.xlsx");
        book = WorkbookFactory.create(inputStream);
        Sheet sheet = book.getSheet("Модели");

        List<ParsedModel> result = parser.parse(sheet);

        assertThat(result)
                .hasSize(4)
                .extracting(ParsedModel::name)
                .containsExactly("Х", "3Х", "4Х", "Ф8");

    }

    private Sheet buildSheet(List<ParsedModel> models) {
        book = new XSSFWorkbook();
        Sheet sheet = book.createSheet();

        int rowNumber = 0;
        Row header = sheet.createRow(rowNumber);
        header.createCell(ModelHeaders.NAME.cellNumber()).setCellValue(ModelHeaders.NAME.title());
        header.createCell(ModelHeaders.TYPE.cellNumber()).setCellValue(ModelHeaders.TYPE.title());
        header.createCell(ModelHeaders.BASE_PRICE.cellNumber()).setCellValue(ModelHeaders.BASE_PRICE.title());

        if (models.isEmpty()) {
            return sheet;
        }

        for (ParsedModel model : models) {
            rowNumber = rowNumber + 1;
            Row row = sheet.createRow(rowNumber);
            row.createCell(ModelHeaders.NAME.cellNumber()).setCellValue(model.name());
            row.createCell(ModelHeaders.TYPE.cellNumber()).setCellValue(model.type().name());
            row.createCell(ModelHeaders.BASE_PRICE.cellNumber()).setCellValue(model.basePrice().doubleValue());
        }

        return sheet;
    }
}
