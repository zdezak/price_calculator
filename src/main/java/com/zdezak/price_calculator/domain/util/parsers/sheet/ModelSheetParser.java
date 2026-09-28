package com.zdezak.price_calculator.domain.util.parsers.sheet;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.springframework.stereotype.Component;

import com.zdezak.price_calculator.domain.ModelType;
import com.zdezak.price_calculator.domain.exception.PriceImportException;
import com.zdezak.price_calculator.domain.util.parsers.dto.ParsedModel;

@Component
public class ModelSheetParser {
    private static final int NAME_CELL_NUMBER = 0;
    private static final int TYPE_CELL_NUMBER = 1;
    private static final int BASE_PRICE_CELL_NUMBER = 2;

    public List<ParsedModel> parse(Sheet sheet) {
        List<ParsedModel> result = new ArrayList<ParsedModel>();
        int rowNumber = 0;
        Row row;
        Row headers = sheet.getRow(rowNumber);
        if (headers == null
                || !isHeader(headers.getCell(NAME_CELL_NUMBER), "Название")
                || !isHeader(headers.getCell(TYPE_CELL_NUMBER), "Тип модели")
                || !isHeader(headers.getCell(BASE_PRICE_CELL_NUMBER), "Базовая цена")) {
            throw new PriceImportException("Invalid headers in models sheet");
        }

        rowNumber = rowNumber + 1;
        row = sheet.getRow(rowNumber);
        if (row == null || isBlankRow(row)) {
            throw new PriceImportException("Table is empty in models sheet");
        }

        boolean dataStarted = false;
        boolean dataEnded = false;

        while (row != null) {

            if (isBlankRow(row)) {
                if (dataStarted) {
                    dataEnded = true;
                }
            } else {
                if (dataEnded) {
                    throw new PriceImportException("Blank row at line " + (rowNumber + 1) + " followed by data. " +
                            "Fix the file or remove trailing rows in models sheet.");
                }
                dataStarted = true;
                result.add(parseRow(row));
            }

            rowNumber = rowNumber + 1;
            row = sheet.getRow(rowNumber);
        }

        return result;
    }

    private boolean isHeader(Cell cell, String header) {
        return cell != null && cell.getStringCellValue().trim().equals(header);
    }

    private ParsedModel parseRow(Row row) {
        try {
            String name = row.getCell(NAME_CELL_NUMBER).getStringCellValue().trim();
            ModelType type = ModelType.valueOf(row.getCell(TYPE_CELL_NUMBER).getStringCellValue().trim());

            BigDecimal basePrice = BigDecimal.valueOf(row.getCell(BASE_PRICE_CELL_NUMBER).getNumericCellValue())
                    .setScale(2, RoundingMode.HALF_UP);
            return new ParsedModel(name, type, basePrice);
        } catch (IllegalArgumentException e) {
            throw new PriceImportException("Model type not found");
        }
    }

    private boolean isBlankRow(Row row) {
        Cell nameCell = row.getCell(NAME_CELL_NUMBER);
        return nameCell == null || nameCell.getStringCellValue().isBlank();
    }
}
