package com.zdezak.price_calculator.domain.util.parsers;

import java.io.IOException;
import java.io.InputStream;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.stereotype.Component;

import com.zdezak.price_calculator.domain.exception.ErrorMessages;
import com.zdezak.price_calculator.domain.exception.PriceImportException;
import com.zdezak.price_calculator.domain.util.parsers.dto.ParsedPrice;
import com.zdezak.price_calculator.domain.util.parsers.sheet.ColorSheetParser;
import com.zdezak.price_calculator.domain.util.parsers.sheet.GlassSheetParser;
import com.zdezak.price_calculator.domain.util.parsers.sheet.ModelColorMatrixParser;
import com.zdezak.price_calculator.domain.util.parsers.sheet.ModelGlassMatrixParser;
import com.zdezak.price_calculator.domain.util.parsers.sheet.ModelSheetParser;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ExcelParser {

    private final ModelSheetParser modelParser;
    private final ColorSheetParser colorParser;
    private final GlassSheetParser glassParser;
    private final ModelColorMatrixParser colorSurchargeParser;
    private final ModelGlassMatrixParser glassSurchargeParser;

    public ParsedPrice parse(InputStream inputStream) throws IOException {
        try (
                Workbook book = WorkbookFactory.create(inputStream)) {

            return ParsedPrice.builder()
                    .models(modelParser.parse(requireSheet(book, "Модели")))
                    .colors(colorParser.parse(requireSheet(book, "Цвета")))
                    .glasses(glassParser.parse(requireSheet(book, "Стекла")))
                    .colorSurcharges(colorSurchargeParser.parse(requireSheet(book, "Наценка за цвет")))
                    .glassSurcharges(glassSurchargeParser.parse(requireSheet(book, "Наценка за стекло")))
                    .build();
        }
    }

    private Sheet requireSheet(Workbook book, String nameSheet) {
        Sheet sheet = book.getSheet(nameSheet);
        if (sheet == null) {
            throw new PriceImportException(String.format(ErrorMessages.SHEET_NOT_FOUND, nameSheet));
        }

        return sheet;
    }
}
