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
import com.zdezak.price_calculator.domain.util.parsers.dto.ParsedModelColor;
import com.zdezak.price_calculator.domain.util.parsers.headers.ModelColorHeaders;

@Component
public class ModelColorMatrixParser {
    public List<ParsedModelColor> parse(Sheet sheet) {
        List<ParsedModelColor> result = new ArrayList<>();
        List<Header> colors = new ArrayList<>();
        int rowNumber = 0;

        Row headers = sheet.getRow(rowNumber);
        if (headers == null || !CellReader.isHeader(headers, ModelColorHeaders.MODEL)) {
            throw new PriceImportException(
                    String.format("Invalid header in color surcharge sheet (column %d)",
                            (ModelColorHeaders.MODEL.cellNumber() + 1)));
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
                                "Data found at position %d after a blank column. Fix the file or remove trailing columns.",
                                (i + 1)));

            }
        }
        if (colors.isEmpty()) {
            throw new PriceImportException(
                    String.format("Not found any color name in color surcharge sheet (column %d)", headerNumber + 1));
        }
        rowNumber++;
        Row row = sheet.getRow(rowNumber);
        if (row == null || CellReader.isBlankRow(row, ModelColorHeaders.MODEL)) {
            throw new PriceImportException("Table is empty in color surcharge sheet");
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
                            String.format("Blank row at line %d followed by data. " +
                                    "Fix the file or remove trailing rows in color surcharge sheet.",
                                    (rowNumber + 1)));
                }
                dataStarted = true;
                for (Header color : colors) {
                    ParsedModelColor pair = parseRow(row, ModelColorHeaders.MODEL, color);
                    result.add(pair);

                }
            }

            rowNumber++;
            row = sheet.getRow(rowNumber);
        }

        return result;
    }

    private ParsedModelColor parseRow(Row row, Header modelHeader, Header colorHeader) {
        String model = CellReader.readString(row, modelHeader);
        String color = colorHeader.title();
        // В этой версии каждая модель может быть сделана в каждом из доступных цветов. 
        // Использование маркеров не предполагается.
        // See ModelGlassMatrixParser for marker-aware parsing.
        BigDecimal surcharge = CellReader.readDecimal(row, colorHeader);

        return new ParsedModelColor(model, color, surcharge);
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
