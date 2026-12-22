package com.zdezak.price_calculator.web.restcontroller;

import java.io.IOException;
import java.io.InputStream;
import java.util.Set;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.zdezak.price_calculator.service.PriceImportService;
import com.zdezak.price_calculator.web.dto.ErrorResponse;
import com.zdezak.price_calculator.web.exception.InvalidFileException;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@Tag(name = "Admin", description = "Price list management")
@RestController
@RequestMapping("/import")
@RequiredArgsConstructor
public class PriceImportController {
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(".xlsx", ".xls");

    private final PriceImportService importService;

    @Operation(summary = "Import price list from Excel", description = "Completely replaces the current price list with data from the uploaded Excel file.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "All new data applied"),
            @ApiResponse(responseCode = "400", description = "File have errors", content = @Content(schema = @Schema(implementation = ErrorResponse.class), examples = {
                    @ExampleObject(name = "duplicates", value = "{\"error\": \"Есть дубликаты на листе 'Модели'\"}"),
                    @ExampleObject(name = "emptyFile", value = "{\"error\": \"Файл пуст\"}"),
                    @ExampleObject(name = "wrongExtension", value = "{\"error\": \"Поддерживаются только файлы .xlsx и .xls\"}") })),
            @ApiResponse(responseCode = "413", description = "File exceeds upload limit", content = @Content(schema = @Schema(implementation = ErrorResponse.class), examples = @ExampleObject(value = "{\"error\": \"Файл превышает допустимый размер\"}")))
    })
    @PostMapping
    public ResponseEntity<String> importPrice(
            @Parameter(description = "Excel file with price data (.xlsx or .xls)") @RequestParam("file") MultipartFile file) {
        validateFile(file);
        try (InputStream in = file.getInputStream()) {
            importService.importFromExcel(in);
        } catch (IOException e) {
            throw new InvalidFileException("Не удалось прочитать файл");
        }
        return ResponseEntity.ok("Файл успешно загружен и цены применены");
    }

    private void validateFile(MultipartFile file) {
        String name = file.getOriginalFilename();
        if (name == null) {
            throw new InvalidFileException("У файла нет имени");
        }
        String lower = name.toLowerCase();
        boolean ok = ALLOWED_EXTENSIONS.stream().anyMatch(lower::endsWith);
        if (!ok) {
            throw new InvalidFileException("Поддерживаются только файлы .xlsx и .xls");
        }
        if (file.isEmpty()) {
            throw new InvalidFileException("Файл пуст");
        }
    }
}
