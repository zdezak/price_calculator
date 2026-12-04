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
import com.zdezak.price_calculator.web.dto.ErrorResponse;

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

    private final PriceImportService importService;

    @Operation(summary = "Import price list from Excel", description = "Completely replaces the current price list with data from the uploaded Excel file.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "All new data applied"),
            @ApiResponse(responseCode = "400", description = "File have errors", content = @Content(schema = @Schema(implementation = ErrorResponse.class), examples = @ExampleObject(value = "{\"error\": \"Есть дубликаты на листе 'Модели'\"}"))),
            @ApiResponse(responseCode = "413", description = "File exceeds upload limit", content = @Content(schema = @Schema(implementation = ErrorResponse.class), examples = @ExampleObject(value = "{\"error\": \"Файл превышает допустимый размер\"}")))
    })
    @PostMapping
    public ResponseEntity<String> importPrice(
            @Parameter(description = "Excel file with price data (.xlsx or .xls)") @RequestParam("file") MultipartFile file) {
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
