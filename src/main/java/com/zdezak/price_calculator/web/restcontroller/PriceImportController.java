package com.zdezak.price_calculator.web.restcontroller;

import java.io.IOException;
import java.io.InputStream;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.zdezak.price_calculator.domain.exception.PriceImportException;
import com.zdezak.price_calculator.service.PriceImportService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/import")
@RequiredArgsConstructor
public class PriceImportController {

    private final PriceImportService importService;

    @PostMapping
    public ResponseEntity<String> importPrice(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            throw new PriceImportException("Файл пуст");
        }
        try (InputStream in = file.getInputStream()) {
            importService.importFromExcel(in);
        } catch (IOException e) {
            throw new PriceImportException("Не удалось прочитать файл");
        }
        return ResponseEntity.ok("Файл успешно загружен и цены применены");
    }
}
