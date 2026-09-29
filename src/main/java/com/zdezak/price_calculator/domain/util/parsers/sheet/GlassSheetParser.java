package com.zdezak.price_calculator.domain.util.parsers.sheet;

import java.util.ArrayList;
import java.util.List;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.springframework.stereotype.Component;

import com.zdezak.price_calculator.domain.ModelType;
import com.zdezak.price_calculator.domain.exception.PriceImportException;
import com.zdezak.price_calculator.domain.util.parsers.CellReader;
import com.zdezak.price_calculator.domain.util.parsers.dto.ParsedGlass;
import com.zdezak.price_calculator.domain.util.parsers.headers.GlassHeaders;

@Component
public class GlassSheetParser {

   public List<ParsedGlass> parse(Sheet sheet) {
      List<ParsedGlass> result = new ArrayList<>();
      Row headers = sheet.getRow(0);
      if (headers == null
            || !CellReader.isHeader(headers, GlassHeaders.NAME)
            || !CellReader.isHeader(headers, GlassHeaders.TYPE)) {
         throw new PriceImportException("Invalid headers in glasses sheet");
      }
      int rowNumber = 1;
      Row row = sheet.getRow(rowNumber);
      if (row == null || CellReader.isBlankRow(row, GlassHeaders.NAME)) {
         throw new PriceImportException("Table is empty in glasses sheet");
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
               throw new PriceImportException("Blank row at line " + (rowNumber + 1) + " followed by data. " +
                     "Fix the file or remove trailing rows in glasses sheet.");
            }
            dataStarted = true;
            result.add(parseRow(row));
         }

         rowNumber++;
         row = sheet.getRow(rowNumber);
      }

      return result;
   }

   private ParsedGlass parseRow(Row row) {
      String name = CellReader.readString(row, GlassHeaders.NAME);
      ModelType type = CellReader.readModelType(row, GlassHeaders.TYPE);

      return new ParsedGlass(name, type);
   }
}
