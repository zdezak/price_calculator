package com.zdezak.price_calculator.web.restcontroller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.zdezak.price_calculator.service.ImportService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/import")
@RequiredArgsConstructor
public class PriceImportController {

    private final ImportService importService;

    @PostMapping
    public void createNewPrice(@RequestBody MultipartFile file){
        //TODO
        importService.parse();
    }
}
