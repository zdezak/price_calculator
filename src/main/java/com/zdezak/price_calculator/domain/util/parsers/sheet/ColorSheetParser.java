package com.zdezak.price_calculator.domain.util.parsers.sheet;

import java.util.ArrayList;
import java.util.List;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.springframework.stereotype.Component;

import com.zdezak.price_calculator.domain.exception.ErrorMessages;
import com.zdezak.price_calculator.domain.exception.PriceImportException;
import com.zdezak.price_calculator.domain.util.parsers.CellReader;
import com.zdezak.price_calculator.domain.util.parsers.dto.ParsedColor;
import com.zdezak.price_calculator.domain.util.parsers.headers.ColorHeaders;

@Component
public class ColorSheetParser {

    public List<ParsedColor> parse(Sheet sheet) {

        List<ParsedColor> result = new ArrayList<>();

        Row headers = sheet.getRow(0);

        if (headers == null) {
            throw new PriceImportException(String.format(ErrorMessages.NO_HEADERS, sheet.getSheetName()));
        }
        if (!CellReader.isHeader(headers, ColorHeaders.NAME)) {
            throw new PriceImportException(String.format(ErrorMessages.INVALID_HEADER, sheet.getSheetName(),
                    ColorHeaders.NAME.cellNumber() + 1, ColorHeaders.NAME.title()));
        }
        int rowNumber = 1;
        Row row = sheet.getRow(rowNumber);
        if (row == null || CellReader.isBlankRow(row, ColorHeaders.NAME)) {
            throw new PriceImportException(String.format(ErrorMessages.TABLE_EMPTY, sheet.getSheetName()));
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
                    throw new PriceImportException(
                            String.format(ErrorMessages.BLANK_ROW_BEFORE_DATA, sheet.getSheetName(), rowNumber + 1));
                }
                dataStarted = true;
                result.add(parseRow(row, sheet.getSheetName()));
            }

            rowNumber = rowNumber + 1;
            row = sheet.getRow(rowNumber);
        }
        return result;
    }

    private ParsedColor parseRow(Row row, String sheetName) {
        try {
            String name = CellReader.readString(row, ColorHeaders.NAME);
            return new ParsedColor(name);
        } catch (Exception e) {
            throw new PriceImportException(String.format("Лист '%s': %s", sheetName, e.getMessage()));
        }
    }

}
