package com.zdezak.price_calculator.domain.util.parsers.sheet;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.springframework.stereotype.Component;

import com.zdezak.price_calculator.domain.ModelType;
import com.zdezak.price_calculator.domain.exception.ErrorMessages;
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

        if (headers == null) {
            throw new PriceImportException(String.format(ErrorMessages.NO_HEADERS, sheet.getSheetName()));
        }
        if (!CellReader.isHeader(headers, ModelHeaders.NAME)) {
            throw new PriceImportException(
                    String.format(ErrorMessages.INVALID_HEADER, sheet.getSheetName(),
                            ModelHeaders.NAME.cellNumber() + 1, ModelHeaders.NAME.title()));
        }
        if (!CellReader.isHeader(headers, ModelHeaders.TYPE)) {
            throw new PriceImportException(
                    String.format(ErrorMessages.INVALID_HEADER, sheet.getSheetName(),
                            ModelHeaders.TYPE.cellNumber() + 1, ModelHeaders.TYPE.title()));
        }
        if (!CellReader.isHeader(headers, ModelHeaders.BASE_PRICE)) {
            throw new PriceImportException(
                    String.format(ErrorMessages.INVALID_HEADER, sheet.getSheetName(),
                            ModelHeaders.BASE_PRICE.cellNumber() + 1, ModelHeaders.BASE_PRICE.title()));
        }

        rowNumber = rowNumber + 1;
        row = sheet.getRow(rowNumber);
        if (row == null || CellReader.isBlankRow(row, ModelHeaders.NAME)) {
            throw new PriceImportException(String.format(ErrorMessages.TABLE_EMPTY, sheet.getSheetName()));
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

    private ParsedModel parseRow(Row row, String sheetName) {
        try {
            String name = CellReader.readString(row, ModelHeaders.NAME);
            ModelType type = CellReader.readModelType(row, ModelHeaders.TYPE);
            BigDecimal basePrice = CellReader.readDecimal(row, ModelHeaders.BASE_PRICE);

            return new ParsedModel(name, type, basePrice);
        } catch (PriceImportException e) {
            throw new PriceImportException(String.format("Лист '%s': %s", sheetName, e.getMessage()));
        }
    }

}
