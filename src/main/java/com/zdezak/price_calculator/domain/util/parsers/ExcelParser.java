package com.zdezak.price_calculator.domain.util.parsers;

import java.io.IOException;
import java.io.InputStream;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.stereotype.Component;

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
                Workbook book = WorkbookFactory.create(inputStream);) {
            Sheet modelSheet = book.getSheet("Модели");
            Sheet colorSheet = book.getSheet("Цвета");
            Sheet glassSheet = book.getSheet("Стекла");
            Sheet colorSurchargeSheet = book.getSheet("Наценка за цвет");
            Sheet glassSurchargeSheet = book.getSheet("Наценка за стекло");

            return ParsedPrice.builder()
                    .models(modelParser.parse(modelSheet))
                    .colors(colorParser.parse(colorSheet))
                    .glasses(glassParser.parse(glassSheet))
                    .colorSurcharges(colorSurchargeParser.parse(colorSurchargeSheet))
                    .glassSurcharges(glassSurchargeParser.parse(glassSurchargeSheet))
                    .build();
        }
    }
}
