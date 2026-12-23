package com.zdezak.price_calculator.domain.util.parsers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.io.IOException;
import java.math.BigDecimal;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.zdezak.price_calculator.domain.ModelType;
import com.zdezak.price_calculator.domain.exception.PriceImportException;

public class CellReaderTest {
    private Workbook book;
    private Sheet sheet;

    @BeforeEach
    void setUp() {
        book = new XSSFWorkbook();
        sheet = book.createSheet();
    }

    @AfterEach
    void tearDown() throws IOException {
        book.close();
    }

    // readString
    @Test
    void readString_returnsTrimmedValue() {
        Header header = new Header(0, "Название");
        Row row = buildRowWithStringCell(header.cellNumber(), "    name  ");

        String result = CellReader.readString(row, header);

        assertThat(result).isEqualTo("name");
    }

    @Test
    void readString_throwsWhenCellIsNumeric() {
        Header header = new Header(0, "Название");
        Row row = buildRowWithNumericCell(header.cellNumber(), 10);

        assertThatExceptionOfType(PriceImportException.class)
                .isThrownBy(() -> CellReader.readString(row, header))
                .withMessageContaining("Название")
                .withMessageContaining("1")
                .withMessageContaining("должно быть текстом");
    }

    @Test
    void readString_throwsWhenCellIsNull() {
        Header header = new Header(0, "Название");
        Row row = sheet.createRow(0);

        assertThatExceptionOfType(PriceImportException.class)
                .isThrownBy(() -> CellReader.readString(row, header))
                .withMessageContaining("Название")
                .withMessageContaining("1")
                .withMessageContaining("отсутствует");
    }

    // readDecimal
    @Test
    void readDecimal_returnsRoundedValue() {
        Header header = new Header(0, "Базовая цена");
        Row row = buildRowWithNumericCell(header.cellNumber(), 100.22);

        BigDecimal result = CellReader.readDecimal(row, header);

        assertEquals(0, result.compareTo(new BigDecimal("100.22")));
    }

    @Test
    void readDecimal_throwsWhenCellIsText() {
        Header header = new Header(0, "Базовая цена");
        Row row = buildRowWithStringCell(header.cellNumber(), "something");

        assertThatExceptionOfType(PriceImportException.class)
                .isThrownBy(() -> CellReader.readDecimal(row, header))
                .withMessageContaining("Базовая цена")
                .withMessageContaining("1")
                .withMessageContaining("должно быть числом");
    }

    // readDecimalOrMarker
    @Test
    void readDecimalOrMarker_returnsNullForMarker() {
        Header header = new Header(0, "Базовая цена");
        Row row = buildRowWithStringCell(header.cellNumber(), CellReader.MARKER);

        BigDecimal result = CellReader.readDecimalOrMarker(row, header);

        assertNull(result);
    }

    @Test
    void readDecimalOrMarker_returnsValueForNumber() {
        Header header = new Header(0, "Базовая цена");
        Row row = buildRowWithNumericCell(header.cellNumber(), 100.22);

        BigDecimal result = CellReader.readDecimalOrMarker(row, header);

        assertEquals(0, result.compareTo(new BigDecimal("100.22")));
    }

    @Test
    void readDecimalOrMarker_throwsForUnSupportedTypeCell() {
        Header header = new Header(0, "Базовая цена");
        Row row = sheet.createRow(0);
        Cell cell = row.createCell(0, CellType.BOOLEAN);
        cell.setCellValue(false);

        assertThatExceptionOfType(PriceImportException.class)
                .isThrownBy(() -> CellReader.readDecimalOrMarker(row, header))
                .withMessageContaining("Базовая цена")
                .withMessageContaining("1")
                .withMessageContaining("неподдерживаемый тип");
    }

    @Test
    void readDecimalOrMarker_throwsForUnexpectedTextMarker() {
        Header header = new Header(0, "Базовая цена");
        Row row = buildRowWithStringCell(header.cellNumber(), "НЕПРАВИЛЬНО");

        assertThatExceptionOfType(PriceImportException.class)
                .isThrownBy(() -> CellReader.readDecimalOrMarker(row, header))
                .withMessageContaining("Базовая цена")
                .withMessageContaining("НЕПРАВИЛЬНО")
                .withMessageContaining("1")
                .withMessageContaining("неожиданный текст")
                .withMessageContaining(CellReader.MARKER);
    }

    @Test
    void readDecimalOrMarker_throwsForEmptyCell() {
        Header header = new Header(0, "Базовая цена");
        Row row = sheet.createRow(0);

        assertThatExceptionOfType(PriceImportException.class)
                .isThrownBy(() -> CellReader.readDecimalOrMarker(row, header))
                .withMessageContaining("Базовая цена")
                .withMessageContaining("отсутствует")
                .withMessageContaining("1")
                .withMessageContaining("Используйте маркер")
                .withMessageContaining(CellReader.MARKER);
    }

    // readModelType
    @Test
    void readModelType_returnsValidType() {
        Header header = new Header(0, "Тип модели");
        Row row = buildRowWithStringCell(header.cellNumber(), "NONE");

        ModelType result = CellReader.readModelType(row, header);

        assertThat(result).isEqualTo(ModelType.NONE);
    }

    @Test
    void readModelType_returnsValidTypeWhenValueLower() {
        Header header = new Header(0, "Тип модели");
        Row row = buildRowWithStringCell(header.cellNumber(), "none");

        ModelType result = CellReader.readModelType(row, header);

        assertThat(result).isEqualTo(ModelType.NONE);
    }

    @Test
    void readModelType_throwsForUnknownType() {
        Header header = new Header(0, "Тип модели");
        Row row = buildRowWithStringCell(header.cellNumber(), "WRONG");

        assertThatExceptionOfType(PriceImportException.class)
                .isThrownBy(() -> CellReader.readModelType(row, header))
                .withMessageContaining("Тип модели")
                .withMessageContaining("1")
                .withMessageContaining("неизвестный тип модели");
    }

    // isHeader
    @Test
    void isHeader_returnsTrueForMatchingHeader() {
        Header header = new Header(0, "Название");
        Row row = buildRowWithStringCell(header.cellNumber(), header.title());

        boolean result = CellReader.isHeader(row, header);

        assertThat(result).isTrue();
    }

    @Test
    void isHeader_returnsFalseForWrongHeader() {
        Header header = new Header(0, "Название");
        Row row = buildRowWithStringCell(header.cellNumber(), "something");

        boolean result = CellReader.isHeader(row, header);

        assertThat(result).isFalse();
    }

    // isBlankRow
    @Test
    void isBlankRow_returnsTrueForEmptyCell() {
        Header header = new Header(0, "Название");
        Row row = sheet.createRow(0);

        boolean result = CellReader.isBlankRow(row, header);

        assertThat(result).isTrue();
    }

    @Test
    void isBlankRow_returnsFalseForNonEmptyCell() {
        Header header = new Header(0, "Название");
        Row row = sheet.createRow(0);
        Cell cell = row.createCell(0);
        cell.setCellValue("something");

        boolean result = CellReader.isBlankRow(row, header);

        assertThat(result).isFalse();
    }

    private Row buildRowWithStringCell(int cellNumber, String value) {
        Row row = sheet.createRow(0);
        Cell cell = row.createCell(cellNumber, CellType.STRING);
        cell.setCellValue(value);

        return row;
    }

    private Row buildRowWithNumericCell(int cellNumber, double value) {
        Row row = sheet.createRow(0);
        Cell cell = row.createCell(cellNumber, CellType.NUMERIC);
        cell.setCellValue(value);

        return row;
    }
}
