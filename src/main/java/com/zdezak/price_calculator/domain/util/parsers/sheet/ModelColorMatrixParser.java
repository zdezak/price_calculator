package com.zdezak.price_calculator.domain.util.parsers.sheet;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.springframework.stereotype.Component;

import com.zdezak.price_calculator.domain.exception.ErrorMessages;
import com.zdezak.price_calculator.domain.exception.PriceImportException;
import com.zdezak.price_calculator.domain.util.parsers.CellReader;
import com.zdezak.price_calculator.domain.util.parsers.Header;
import com.zdezak.price_calculator.domain.util.parsers.dto.ParsedModelColor;
import com.zdezak.price_calculator.domain.util.parsers.headers.ModelColorHeaders;

@Component
public class ModelColorMatrixParser {
    public List<ParsedModelColor> parse(Sheet sheet) {
        List<ParsedModelColor> result = new ArrayList<>();
        List<Header> colors = new ArrayList<>();
        int rowNumber = 0;

        Row headers = sheet.getRow(rowNumber);
        if (headers == null) {
            throw new PriceImportException(
                    String.format(ErrorMessages.NO_HEADERS, sheet.getSheetName()));
        }
        if (!CellReader.isHeader(headers, ModelColorHeaders.MODEL)) {
            throw new PriceImportException(
                    String.format(ErrorMessages.INVALID_HEADER, sheet.getSheetName(),
                            ModelColorHeaders.MODEL.cellNumber() + 1,
                            ModelColorHeaders.MODEL.title()));
        }
        int headerNumber = 1;
        Cell header = headers.getCell(headerNumber);
        while (header != null && !isBlankHeaderCell(header)) {
            colors.add(new Header(headerNumber, header.getStringCellValue().trim()));
            headerNumber++;
            header = headers.getCell(headerNumber);
        }
        short lastCellNum = headers.getLastCellNum();
        for (int i = headerNumber; i < lastCellNum; i++) {
            if (!isBlankHeaderCell(headers.getCell(i))) {
                throw new PriceImportException(
                        String.format(
                                ErrorMessages.BLANK_COLUMN_BEFORE_DATA, sheet.getSheetName(), i + 1));

            }
        }
        if (colors.isEmpty()) {
            throw new PriceImportException(
                    String.format(ErrorMessages.NOT_FOUND_NAMES, sheet.getSheetName(), "цветов", headerNumber + 1));
        }
        rowNumber++;
        Row row = sheet.getRow(rowNumber);
        if (row == null || CellReader.isBlankRow(row, ModelColorHeaders.MODEL)) {
            throw new PriceImportException(String.format(ErrorMessages.TABLE_EMPTY, sheet.getSheetName()));
        }

        boolean dataStarted = false;
        boolean dataEnded = false;
        while (row != null) {
            if (CellReader.isBlankRow(row, ModelColorHeaders.MODEL)) {
                if (dataStarted) {
                    dataEnded = true;
                }
            } else {
                if (dataEnded) {
                    throw new PriceImportException(
                            String.format(ErrorMessages.BLANK_ROW_BEFORE_DATA, sheet.getSheetName(), (rowNumber + 1)));
                }
                dataStarted = true;
                for (Header color : colors) {
                    ParsedModelColor pair = parseRow(row, ModelColorHeaders.MODEL, color, sheet.getSheetName());
                    result.add(pair);

                }
            }

            rowNumber++;
            row = sheet.getRow(rowNumber);
        }

        return result;
    }

    private ParsedModelColor parseRow(Row row, Header modelHeader, Header colorHeader, String sheetName) {
        try {
            String model = CellReader.readString(row, modelHeader);
            String color = colorHeader.title();
            // В этой версии каждая модель может быть сделана в каждом из доступных цветов.
            // Использование маркеров не предполагается.
            // See ModelGlassMatrixParser for marker-aware parsing.
            BigDecimal surcharge = CellReader.readDecimal(row, colorHeader);

            return new ParsedModelColor(model, color, surcharge);
        } catch (Exception e) {
            throw new PriceImportException(String.format("Лист '%s': %s", sheetName, e.getMessage()));
        }
    }

    private boolean isBlankHeaderCell(Cell cell) {
        if (cell == null)
            return true;
        if (cell.getCellType() == CellType.BLANK)
            return true;
        if (cell.getCellType() == CellType.STRING) {
            return cell.getStringCellValue().trim().isEmpty();
        }
        return false;
    }
}
