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
import com.zdezak.price_calculator.domain.util.parsers.dto.ParsedModelGlass;
import com.zdezak.price_calculator.domain.util.parsers.headers.ModelGlassHeaders;

@Component
public class ModelGlassMatrixParser {
    public List<ParsedModelGlass> parse(Sheet sheet) {
        List<ParsedModelGlass> result = new ArrayList<>();
        List<Header> glasses = new ArrayList<>();
        int rowNumber = 0;

        Row headers = sheet.getRow(rowNumber);
        if (headers == null) {
            throw new PriceImportException(String.format(ErrorMessages.NO_HEADERS, sheet.getSheetName()));
        }
        if (!CellReader.isHeader(headers, ModelGlassHeaders.MODEL)) {
            throw new PriceImportException(String.format(ErrorMessages.INVALID_HEADER, sheet.getSheetName(),
                    ModelGlassHeaders.MODEL.cellNumber() + 1, ModelGlassHeaders.MODEL.title()));
        }

        int headerNumber = 1;
        Cell header = headers.getCell(headerNumber);
        while (header != null && !isBlankHeaderCell(header)) {
            glasses.add(new Header(headerNumber, header.getStringCellValue().trim()));
            headerNumber++;
            header = headers.getCell(headerNumber);
        }
        short lastCellNum = headers.getLastCellNum();
        for (int i = headerNumber; i < lastCellNum; i++) {
            if (!isBlankHeaderCell(headers.getCell(i))) {
                throw new PriceImportException(String.format(ErrorMessages.BLANK_COLUMN_BEFORE_DATA,sheet.getSheetName(), i+1));

            }
        }

        if (glasses.isEmpty()) {
            throw new PriceImportException(String.format(ErrorMessages.NOT_FOUND_NAMES, sheet.getSheetName(), "стекол", 2));
        }

        rowNumber++;
        Row row = sheet.getRow(rowNumber);
        if (row == null || CellReader.isBlankRow(row, ModelGlassHeaders.MODEL)) {
            throw new PriceImportException(String.format(ErrorMessages.TABLE_EMPTY, sheet.getSheetName()));
        }
        boolean dataStarted = false;
        boolean dataEnded = false;
        while (row != null) {
            if (CellReader.isBlankRow(row, ModelGlassHeaders.MODEL)) {
                if (dataStarted) {
                    dataEnded = true;
                }
            } else {
                if (dataEnded) {
                    throw new PriceImportException(
                            String.format(ErrorMessages.BLANK_ROW_BEFORE_DATA, sheet.getSheetName(), rowNumber + 1));
                }
                dataStarted = true;
                for (Header glass : glasses) {
                    ParsedModelGlass pair = parseRow(row, ModelGlassHeaders.MODEL, glass, sheet.getSheetName());
                    if (pair.surcharge() != null) {
                        result.add(pair);
                    }

                }
            }

            rowNumber++;
            row = sheet.getRow(rowNumber);
        }
        return result;
    }

    private ParsedModelGlass parseRow(Row row, Header modelHeader, Header glassHeader, String sheetName) {
        try {
            String model = CellReader.readString(row, modelHeader);
            String glass = glassHeader.title();
            BigDecimal surcharge = CellReader.readDecimalOrMarker(row, glassHeader);

            return new ParsedModelGlass(model, glass, surcharge);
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
