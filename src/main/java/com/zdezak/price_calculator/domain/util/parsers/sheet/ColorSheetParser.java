package com.zdezak.price_calculator.domain.util.parsers.sheet;

import java.util.ArrayList;
import java.util.List;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.springframework.stereotype.Component;

import com.zdezak.price_calculator.domain.exception.PriceImportException;
import com.zdezak.price_calculator.domain.util.parsers.dto.ParsedColor;

@Component
public class ColorSheetParser {

    private static final int NAME_CELL_NUMBER = 0;

    public List<ParsedColor> parse(Sheet sheet) {

        List<ParsedColor> result = new ArrayList<>();

        Row headers = sheet.getRow(0);
        if (headers == null || !isHeader(headers.getCell(NAME_CELL_NUMBER), "Название")) {
            throw new PriceImportException("Invalid headers in colors sheet");
        }
        int rowNumber = 1;
        Row row = sheet.getRow(rowNumber);
        if (row == null || isBlankRow(row)) {
            throw new PriceImportException("Table is empty in colors sheet");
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
                            "Fix the file or remove trailing rows in colors sheet.");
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

    private ParsedColor parseRow(Row row) {
        String name = row.getCell(NAME_CELL_NUMBER).getStringCellValue().trim();
        return new ParsedColor(name);
    }

    private boolean isBlankRow(Row row) {
        Cell colorCell = row.getCell(NAME_CELL_NUMBER);
        return colorCell == null || colorCell.getStringCellValue().isBlank();
    }
}
