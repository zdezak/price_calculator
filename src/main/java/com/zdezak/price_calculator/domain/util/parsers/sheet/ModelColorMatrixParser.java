package com.zdezak.price_calculator.domain.util.parsers.sheet;

import java.util.List;

import org.apache.poi.ss.usermodel.Sheet;
import org.springframework.stereotype.Component;

import com.zdezak.price_calculator.domain.util.parsers.dto.ParsedModelColor;

@Component
public class ModelColorMatrixParser {
    public List<ParsedModelColor> parse(Sheet sheet) {
        // TODO
        return List.of();
    }
}
