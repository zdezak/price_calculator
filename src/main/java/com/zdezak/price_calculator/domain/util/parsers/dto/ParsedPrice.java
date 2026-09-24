package com.zdezak.price_calculator.domain.util.parsers.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Builder 
@Getter
@AllArgsConstructor 
public class ParsedPrice {

    private List<ParsedModel> models;
    private List<ParsedColor> colors;
    private List<ParsedGlass> glasses;
    private List<ParsedModelColor> colorSurcharges;
    private List<ParsedModelGlass> glassSurcharges;

}
