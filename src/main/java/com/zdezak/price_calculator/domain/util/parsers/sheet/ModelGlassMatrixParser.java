package com.zdezak.price_calculator.domain.util.parsers.sheet;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.springframework.stereotype.Component;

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
        if (headers == null || !CellReader.isHeader(headers, ModelGlassHeaders.MODEL)) {
            throw new PriceImportException("Invalid header in glass surcharge sheet (column "
                    + (ModelGlassHeaders.MODEL.cellNumber() + 1) + ")");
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
                throw new PriceImportException("Data found at position "+(i+1)+" after a blank column. Fix the file or remove trailing columns.");

            }
        }

        if (glasses.isEmpty()) {
            throw new PriceImportException("Not found any glass name in glass surcharge sheet (column 2)");
        }

        rowNumber++;
        Row row = sheet.getRow(rowNumber);
        if (row == null || CellReader.isBlankRow(row, ModelGlassHeaders.MODEL)) {
            throw new PriceImportException("Table is empty in glass surcharge sheet");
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
                    throw new PriceImportException("Blank row at line " + (rowNumber + 1) + " followed by data. " +
                            "Fix the file or remove trailing rows in glass surcharge sheet.");
                }
                dataStarted = true;
                for (Header glass : glasses) {
                    ParsedModelGlass pair = parseRow(row, ModelGlassHeaders.MODEL, glass);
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

    private ParsedModelGlass parseRow(Row row, Header modelHeader, Header glassHeader) {
        String model = CellReader.readString(row, modelHeader);
        String glass = glassHeader.title();
        BigDecimal surcharge = CellReader.readDecimalOrMarker(row, glassHeader);

        return new ParsedModelGlass(model, glass, surcharge);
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
