package com.zdezak.price_calculator.domain.util.parsers.sheet;

import java.util.ArrayList;
import java.util.List;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.springframework.stereotype.Component;

import com.zdezak.price_calculator.domain.ModelType;
import com.zdezak.price_calculator.domain.exception.ErrorMessages;
import com.zdezak.price_calculator.domain.exception.PriceImportException;
import com.zdezak.price_calculator.domain.util.parsers.CellReader;
import com.zdezak.price_calculator.domain.util.parsers.dto.ParsedGlass;
import com.zdezak.price_calculator.domain.util.parsers.headers.GlassHeaders;

@Component
public class GlassSheetParser {

   public List<ParsedGlass> parse(Sheet sheet) {
      List<ParsedGlass> result = new ArrayList<>();
      Row headers = sheet.getRow(0);
      if (headers == null) {
         throw new PriceImportException(String.format(ErrorMessages.NO_HEADERS, sheet.getSheetName()));
      }
      if (!CellReader.isHeader(headers, GlassHeaders.NAME)) {
         throw new PriceImportException(String.format(ErrorMessages.INVALID_HEADER, sheet.getSheetName(),
               GlassHeaders.NAME.cellNumber() + 1, GlassHeaders.NAME.title()));
      }
      if (!CellReader.isHeader(headers, GlassHeaders.TYPE)) {
         throw new PriceImportException(String.format(ErrorMessages.INVALID_HEADER, sheet.getSheetName(),
               GlassHeaders.TYPE.cellNumber() + 1, GlassHeaders.TYPE.title()));
      }
      int rowNumber = 1;
      Row row = sheet.getRow(rowNumber);
      if (row == null || CellReader.isBlankRow(row, GlassHeaders.NAME)) {
         throw new PriceImportException(String.format(ErrorMessages.TABLE_EMPTY, sheet.getSheetName()));
      }
      boolean dataStarted = false;
      boolean dataEnded = false;
      while (row != null) {
         if (CellReader.isBlankRow(row, GlassHeaders.NAME)) {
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

         rowNumber++;
         row = sheet.getRow(rowNumber);
      }

      return result;
   }

   private ParsedGlass parseRow(Row row, String sheetName) {
      try {
         String name = CellReader.readString(row, GlassHeaders.NAME);
         ModelType type = CellReader.readModelType(row, GlassHeaders.TYPE);

         return new ParsedGlass(name, type);
      } catch (Exception e) {
         throw new PriceImportException(String.format("Лист '%s': %s", sheetName, e.getMessage()));
      }
   }
}
