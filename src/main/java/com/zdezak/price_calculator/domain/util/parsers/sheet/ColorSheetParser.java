package com.zdezak.price_calculator.domain.util.parsers.sheet;

import java.util.ArrayList;
import java.util.List;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.springframework.stereotype.Component;

import com.zdezak.price_calculator.domain.exception.PriceImportException;
import com.zdezak.price_calculator.domain.util.parsers.CellReader;
import com.zdezak.price_calculator.domain.util.parsers.dto.ParsedColor;

@Component
public class ColorSheetParser {

    private static final int NAME_CELL_NUMBER = 0;
    private static final String NAME_CELL = "Название";

    public List<ParsedColor> parse(Sheet sheet) {

        List<ParsedColor> result = new ArrayList<>();

        Row headers = sheet.getRow(0);

        if (headers == null || !CellReader.isHeader(headers, NAME_CELL_NUMBER, NAME_CELL)) {
            throw new PriceImportException("Invalid headers in colors sheet");
        }
        int rowNumber = 1;
        Row row = sheet.getRow(rowNumber);
        if (row == null || CellReader.isBlankRow(row, NAME_CELL_NUMBER)) {
            throw new PriceImportException("Table is empty in colors sheet");
        }

        boolean dataStarted = false;
        boolean dataEnded = false;

        while (row != null) {

            if (CellReader.isBlankRow(row, NAME_CELL_NUMBER)) {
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

    private ParsedColor parseRow(Row row) {
        String name = CellReader.readString(row, NAME_CELL_NUMBER, NAME_CELL);
        return new ParsedColor(name);
    }

}
