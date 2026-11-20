package com.zdezak.price_calculator.service;

import java.io.IOException;
import java.io.InputStream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.zdezak.price_calculator.domain.exception.PriceImportException;
import com.zdezak.price_calculator.domain.util.parsers.ExcelParser;
import com.zdezak.price_calculator.domain.util.parsers.dto.ParsedPrice;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PriceImportService {
    private static final Logger log = LoggerFactory.getLogger(PriceImportService.class);

    private final ExcelParser parser;
    private final PricePersistenceService persistenceService;

    public void importFromExcel(InputStream in) {
        log.info("Starting price import");

        try {
            ParsedPrice parsed = parser.parse(in);

            log.info(
                    "Parsed: {} models, {} colors, {} glasses, {} color pairs. {} glass pairs",
                    parsed.getModels().size(), parsed.getColors().size(), parsed.getGlasses().size(),
                    parsed.getColorSurcharges().size(), parsed.getGlassSurcharges().size());

            persistenceService.replaceAll(parsed);

            log.info("Price import completed");

        } catch (IOException e) {
            log.warn("Price import failed with IOException: {}" + e.getMessage(), e);
            throw new PriceImportException("Не удалось прочитать файл при загрузке в базу данных");
        }

    }
}
