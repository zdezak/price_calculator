package com.zdezak.price_calculator.service;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import com.zdezak.price_calculator.domain.ModelType;
import com.zdezak.price_calculator.domain.entity.Model;
import com.zdezak.price_calculator.domain.exception.PriceImportException;
import com.zdezak.price_calculator.domain.util.parsers.dto.ParsedColor;
import com.zdezak.price_calculator.domain.util.parsers.dto.ParsedGlass;
import com.zdezak.price_calculator.domain.util.parsers.dto.ParsedModel;
import com.zdezak.price_calculator.domain.util.parsers.dto.ParsedModelColor;
import com.zdezak.price_calculator.domain.util.parsers.dto.ParsedModelGlass;
import com.zdezak.price_calculator.domain.util.parsers.dto.ParsedPrice;
import com.zdezak.price_calculator.repository.ModelRepository;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import(PricePersistenceService.class)
class PricePersistenceServiceTransactionTest {

    @Autowired
    private PricePersistenceService service;

    @Autowired
    private ModelRepository modelRepository;

    @Test
    void shouldRollback_whenImportFails() {
        // 1. Загрузить начальные данные (старые)
        Model old = new Model();
        old.setName("Старая модель");
        old.setModelType(ModelType.NONE);
        old.setBasePrice(BigDecimal.valueOf(500));
        modelRepository.save(old);

        // 2. Собрать ParsedPrice с ошибкой (например, модель не найдена в наценке)
        ParsedPrice broken = ParsedPrice.builder()
                .models(List.of(new ParsedModel("Новая", ModelType.NONE, BigDecimal.valueOf(1000))))
                .colors(List.of(new ParsedColor("Цвет")))
                .glasses(List.of(new ParsedGlass("Нет", ModelType.NONE)))
                .colorSurcharges(List.of(new ParsedModelColor("Новая", "Цвет", BigDecimal.valueOf(100))))
                .glassSurcharges(List.of(new ParsedModelGlass("Несуществующая", "Нет", BigDecimal.valueOf(100))))
                .build();

        // 3. Вызвать replaceAll — должен упасть
        assertThatThrownBy(() -> service.replaceAll(broken))
                .isInstanceOf(PriceImportException.class);

        // 4. Проверить, что старые данные остались
        assertThat(modelRepository.findByName("Старая модель").isPresent());
        assertThat(modelRepository.findByName("Новая").isEmpty());
    }
}
