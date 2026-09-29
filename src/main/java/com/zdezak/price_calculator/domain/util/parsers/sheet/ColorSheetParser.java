package com.zdezak.price_calculator.domain.util.parsers.sheet;

import java.util.ArrayList;
import java.util.List;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.springframework.stereotype.Component;

import com.zdezak.price_calculator.domain.exception.PriceImportException;
import com.zdezak.price_calculator.domain.util.parsers.CellReader;
import com.zdezak.price_calculator.domain.util.parsers.dto.ParsedColor;
import com.zdezak.price_calculator.domain.util.parsers.headers.ColorHeaders;

@Component
public class ColorSheetParser {

    public List<ParsedColor> parse(Sheet sheet) {

        List<ParsedColor> result = new ArrayList<>();

        Row headers = sheet.getRow(0);

        if (headers == null || !CellReader.isHeader(headers, ColorHeaders.NAME)) {
            throw new PriceImportException("Invalid headers in colors sheet");
        }
        int rowNumber = 1;
        Row row = sheet.getRow(rowNumber);
        if (row == null || CellReader.isBlankRow(row, ColorHeaders.NAME)) {
            throw new PriceImportException("Table is empty in colors sheet");
        }

        boolean dataStarted = false;
        boolean dataEnded = false;

        while (row != null) {

            if (CellReader.isBlankRow(row, ColorHeaders.NAME)) {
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
        String name = CellReader.readString(row, ColorHeaders.NAME);
        return new ParsedColor(name);
    }

}
