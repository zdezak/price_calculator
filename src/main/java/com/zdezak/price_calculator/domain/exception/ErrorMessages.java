package com.zdezak.price_calculator.domain.exception;

public final class ErrorMessages {
    // Excel parser
    public static final String SHEET_NOT_FOUND = "Лист '%s' не найден в файле.";

    // Sheet Parsers
    public static final String NO_HEADERS = "Лист '%s': Заголовки отсутствуют.";
    public static final String INVALID_HEADER = "Лист '%s': неверный заголовок в столбце %d. Ожидается '%s'.";
    public static final String TABLE_EMPTY = "Лист '%s': таблица пустая.";
    public static final String BLANK_ROW_BEFORE_DATA = "Лист '%s': пустая строка между данными. Есть данные в строке %d. Исправьте файл или удалите лишние строки.";
    public static final String BLANK_COLUMN_BEFORE_DATA = "Лист '%s': пустой столбец между данными. Есть данные в столбце %d. Исправьте файл или удалите лишние столбцы.";
    public static final String NOT_FOUND_NAMES = "Лист '%s': не найдены какие-либо наименования %s (столбец %d).";

    // Cell Reader
    public static final String CELL_MISSING = "Поле '%s' отсутствует (строка %d).";
    public static final String CELL_MISSING_MARKER = "Поле '%s' отсутствует (строка %d). Используйте маркер '%s' для неиспользуемых ячеек.";
    public static final String MUST_BE_TEXT = "Поле '%s' должно быть текстом (строка %d).";
    public static final String MUST_BE_NUMERIC = "Поле '%s' должно быть числом (строка %d).";
    public static final String UNKNOWN_MODEL_TYPE = "Поле '%s': неизвестный тип модели (строка %d).";
    public static final String UNKNOWN_TEXT_MARKER = "Поле '%s': неожиданный текст '%s' (строка %d). Используйте маркер '%s' для неиспользуемых ячеек.";
    public static final String UNSUPPORTED_TYPE_MARKER = "Поле '%s' имеет неподдерживаемый тип (строка %d).";

    // Calculate
    public static final String MODEL_NOT_FOUND = "Модель не найден. Возможно, прайс был обновлён — обновите страницу.";
    public static final String COLOR_SURCHARGE_NOT_FOUND = "Для выбранной модели цвет недоступен. Проверьте, что модель и цвет существуют в прайсе.";
    public static final String GLASS_SURCHARGE_NOT_FOUND = "Для выбранной модели стекло недоступно. Проверьте, что модель и стекло существуют в прайсе.";
    public static final String INVALID_HEIGHT = "Высота %d мм должна быть в диапазоне от %d до %d мм.";
    public static final String INVALID_WIDTH = "Ширина %d мм должна быть в диапазоне от %d до %d мм.";

    private ErrorMessages() {

    }
}
