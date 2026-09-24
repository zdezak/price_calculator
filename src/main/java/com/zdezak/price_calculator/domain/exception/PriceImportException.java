package com.zdezak.price_calculator.domain.exception;

public class PriceImportException  extends RuntimeException{
    public PriceImportException(String message){
        super(message);
    }
}
