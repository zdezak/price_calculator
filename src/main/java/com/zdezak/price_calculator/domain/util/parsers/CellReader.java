package com.zdezak.price_calculator.domain.util.parsers;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.springframework.stereotype.Component;

import com.zdezak.price_calculator.domain.ModelType;
import com.zdezak.price_calculator.domain.exception.PriceImportException;

@Component
public class CellReader {

    public static String readString(Row row, int cellNumber, String fieldName) {
        Cell cell = row.getCell(cellNumber);

        if (cell == null || cell.getCellType() != CellType.STRING) {
            throw new PriceImportException(fieldName + " must be text (row " + (row.getRowNum() + 1) + ")");
        }

        return cell.getStringCellValue().trim();
    }

    public static BigDecimal readDecimal(Row row, int cellNumber, String fieldName) {
        Cell cell = row.getCell(cellNumber);
        if (cell == null || cell.getCellType() != CellType.NUMERIC) {
            throw new PriceImportException(fieldName + " must be numeric (row " + (row.getRowNum() + 1) + ")");
        }
        BigDecimal decimal = BigDecimal.valueOf(cell.getNumericCellValue()).setScale(2, RoundingMode.HALF_UP);

        return decimal;
    }

    public static ModelType readModelType(Row row, int cellNumber, String fieldName) {
        String raw = readString(row, cellNumber, fieldName);
        ModelType modelType;
        try {
            modelType = ModelType.valueOf(raw);
        } catch (Exception e) {
            throw new PriceImportException(
                    "Unknown " + fieldName + " '" + raw + "' (row " + (row.getRowNum() + 1) + ")");
        }

        return modelType;
    }

    public static boolean isHeader(Row row, int cellNumber, String fieldName) {
        String header = readString(row, cellNumber, fieldName);

        return header.equals(fieldName);
    }

    /**
     * Строка считается пустой, если ключевая ячейка (например, название)
     * отсутствует или пустая. Остальные ячейки не проверяются.
     */
    public static boolean isBlankRow(Row row, int keyCellIndex) {
        Cell cell = row.getCell(keyCellIndex);
        return cell == null || cell.getStringCellValue().isBlank();
    }

}
