package com.zdezak.price_calculator.domain.util.parsers.headers;

import com.zdezak.price_calculator.domain.util.parsers.Header;

public final class GlassHeaders {
    public static final Header NAME = new Header(0, "Название");
    public static final Header TYPE = new Header(1, "Тип модели");

    private GlassHeaders() {
        
    }
}
