package com.zdezak.price_calculator.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.zdezak.price_calculator.domain.util.parsers.ExcelParser;

import lombok.RequiredArgsConstructor;


@Service 
@Transactional
@RequiredArgsConstructor 
public class ImportService {
    
    private final ExcelParser parser;

    public void parse(){
        
    };
}
