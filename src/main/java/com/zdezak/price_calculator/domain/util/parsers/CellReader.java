package com.zdezak.price_calculator.domain.util.parsers;

import java.math.BigDecimal;
import java.math.RoundingMode;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import com.zdezak.price_calculator.domain.ModelType;
import com.zdezak.price_calculator.domain.exception.PriceImportException;

public final class CellReader {
    public static final String MARKER = "Не используется";

    public static String readString(Row row, Header header) {
        Cell cell = row.getCell(header.cellNumber());

        if (cell == null || cell.getCellType() != CellType.STRING) {
            throw new PriceImportException(header.title() + " must be text (row " + (row.getRowNum() + 1) + ")");
        }

        return cell.getStringCellValue().trim();
    }

    public static BigDecimal readDecimal(Row row, Header header) {
        Cell cell = row.getCell(header.cellNumber());
        if (cell == null || cell.getCellType() != CellType.NUMERIC) {
            throw new PriceImportException(header.title() + " must be numeric (row " + (row.getRowNum() + 1) + ")");
        }
        BigDecimal decimal = BigDecimal.valueOf(cell.getNumericCellValue()).setScale(2, RoundingMode.HALF_UP);

        return decimal;
    }

    public static BigDecimal readDecimalOrMarker(Row row, Header header) {
        Cell cell = row.getCell(header.cellNumber());
        if(cell == null){
            throw new PriceImportException(header.title() + " is empty (row " + (row.getRowNum() + 1) + "). Use marker '" + MARKER + "' for unused cells");
        }
        if(cell.getCellType() == CellType.STRING){
            String s = cell.getStringCellValue().trim();
            if(s.equals(MARKER)) return null;
            throw new PriceImportException(header.title() + " has unexpected text '"+s+"' (row "+(row.getRowNum()+1)+")");
        }
        if (cell.getCellType() == CellType.NUMERIC) {
            return BigDecimal.valueOf(cell.getNumericCellValue()).setScale(2, RoundingMode.HALF_UP);
        }
        throw new PriceImportException(header.title() + " has unsupported type (row " + (row.getRowNum() + 1) + ")");
    }

    public static ModelType readModelType(Row row, Header header) {
        String raw = readString(row, header);
        ModelType modelType;
        try {
            modelType = ModelType.valueOf(raw);
        } catch (Exception e) {
            throw new PriceImportException(
                    "Unknown " + header.title() + " '" + raw + "' (row " + (row.getRowNum() + 1) + ")");
        }

        return modelType;
    }

    public static boolean isHeader(Row row, Header header) {
        Cell cell = row.getCell(header.cellNumber());
        if (cell == null || cell.getCellType() != CellType.STRING) {
            return false;
        }
        return cell.getStringCellValue().trim().equals(header.title());
    }

    /**
     * Строка считается пустой, если ключевая ячейка (например, название)
     * отсутствует или пустая. Остальные ячейки не проверяются.
     */
    public static boolean isBlankRow(Row row, Header header) {
        Cell cell = row.getCell(header.cellNumber());
        return cell == null || cell.getStringCellValue().isBlank();
    }

    private CellReader() {

    }
}
