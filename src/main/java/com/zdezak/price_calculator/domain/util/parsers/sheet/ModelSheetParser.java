package com.zdezak.price_calculator.domain.util.parsers.sheet;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.springframework.stereotype.Component;

import com.zdezak.price_calculator.domain.ModelType;
import com.zdezak.price_calculator.domain.exception.PriceImportException;
import com.zdezak.price_calculator.domain.util.parsers.CellReader;
import com.zdezak.price_calculator.domain.util.parsers.dto.ParsedModel;
import com.zdezak.price_calculator.domain.util.parsers.headers.ModelHeaders;

@Component
public class ModelSheetParser {

    public List<ParsedModel> parse(Sheet sheet) {
        List<ParsedModel> result = new ArrayList<>();
        int rowNumber = 0;
        Row row;
        Row headers = sheet.getRow(rowNumber);
        if (headers == null
                || !CellReader.isHeader(headers, ModelHeaders.NAME)
                || !CellReader.isHeader(headers, ModelHeaders.TYPE)
                || !CellReader.isHeader(headers, ModelHeaders.BASE_PRICE)) {
            throw new PriceImportException("Invalid headers in models sheet");
        }

        rowNumber = rowNumber + 1;
        row = sheet.getRow(rowNumber);
        if (row == null || CellReader.isBlankRow(row, ModelHeaders.NAME)) {
            throw new PriceImportException("Table is empty in models sheet");
        }

        boolean dataStarted = false;
        boolean dataEnded = false;

        while (row != null) {

            if (CellReader.isBlankRow(row, ModelHeaders.NAME)) {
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

    private ParsedModel parseRow(Row row) {
        String name = CellReader.readString(row, ModelHeaders.NAME);
        ModelType type = CellReader.readModelType(row, ModelHeaders.TYPE);
        BigDecimal basePrice = CellReader.readDecimal(row, ModelHeaders.BASE_PRICE);
        
        return new ParsedModel(name, type, basePrice);
    }

}
