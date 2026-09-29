package com.zdezak.price_calculator.domain.util.parsers.headers;

import com.zdezak.price_calculator.domain.util.parsers.Header;

public final class ModelHeaders {
    public static final Header NAME = new Header(0, "Название");
    public static final Header TYPE = new Header(1, "Тип модели");
    public static final Header BASE_PRICE = new Header(2, "Базовая цена");

    private ModelHeaders() {

    };
}
