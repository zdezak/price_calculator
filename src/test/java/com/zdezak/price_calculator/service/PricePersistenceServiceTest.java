package com.zdezak.price_calculator.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import com.zdezak.price_calculator.domain.ModelType;
import com.zdezak.price_calculator.domain.entity.Color;
import com.zdezak.price_calculator.domain.entity.Glass;
import com.zdezak.price_calculator.domain.entity.Model;
import com.zdezak.price_calculator.domain.entity.ModelColorSurcharge;
import com.zdezak.price_calculator.domain.entity.ModelGlassSurcharge;
import com.zdezak.price_calculator.domain.exception.PriceImportException;
import com.zdezak.price_calculator.domain.util.parsers.dto.ParsedColor;
import com.zdezak.price_calculator.domain.util.parsers.dto.ParsedGlass;
import com.zdezak.price_calculator.domain.util.parsers.dto.ParsedModel;
import com.zdezak.price_calculator.domain.util.parsers.dto.ParsedModelColor;
import com.zdezak.price_calculator.domain.util.parsers.dto.ParsedModelGlass;
import com.zdezak.price_calculator.domain.util.parsers.dto.ParsedPrice;
import com.zdezak.price_calculator.repository.ColorRepository;
import com.zdezak.price_calculator.repository.GlassRepository;
import com.zdezak.price_calculator.repository.ModelColorSurchargeRepository;
import com.zdezak.price_calculator.repository.ModelGlassSurchargeRepository;
import com.zdezak.price_calculator.repository.ModelRepository;

@ExtendWith(MockitoExtension.class)
public class PricePersistenceServiceTest {
    @Mock
    ModelRepository modelRepository;
    @Mock
    ColorRepository colorRepository;
    @Mock
    GlassRepository glassRepository;
    @Mock
    ModelColorSurchargeRepository modelColorSurchargeRepository;
    @Mock
    ModelGlassSurchargeRepository modelGlassSurchargeRepository;

    @InjectMocks
    PricePersistenceService pricePersistenceService;

    @Test
    void shouldPersistCompatiblePair() {
        ParsedModel parsedModel = new ParsedModel("Х", ModelType.NONE, BigDecimal.valueOf(1000));
        ParsedColor parsedColor = new ParsedColor("Бетон серый");
        ParsedGlass parsedGlass = new ParsedGlass("Нет", ModelType.NONE);
        ParsedModelColor modelColor = new ParsedModelColor(parsedModel.name(), parsedColor.name(),
                BigDecimal.valueOf(100));
        ParsedModelGlass modelGlass = new ParsedModelGlass(parsedModel.name(), parsedGlass.name(),
                BigDecimal.valueOf(100));

        Model model = new Model();
        model.setName(parsedModel.name());
        model.setModelType(parsedModel.type());
        model.setBasePrice(parsedModel.basePrice());
        Color color = new Color();
        color.setName(parsedColor.name());
        Glass glass = new Glass();
        glass.setName(parsedGlass.name());
        glass.setModelType(parsedGlass.modelType());

        ParsedPrice parsedPrice = ParsedPrice.builder()
                .models(List.of(parsedModel))
                .colors(List.of(parsedColor))
                .glasses(List.of(parsedGlass))
                .colorSurcharges(List.of(modelColor))
                .glassSurcharges(List.of(modelGlass))
                .build();

        when(modelRepository.saveAll(any())).thenReturn(List.of(model));
        when(colorRepository.saveAll(any())).thenReturn(List.of(color));
        when(glassRepository.saveAll(any())).thenReturn(List.of(glass));

        pricePersistenceService.replaceAll(parsedPrice);

        InOrder inOrder = Mockito.inOrder(
                modelColorSurchargeRepository,
                modelGlassSurchargeRepository,
                modelRepository,
                colorRepository,
                glassRepository);

        inOrder.verify(modelColorSurchargeRepository).deleteAll();
        inOrder.verify(modelGlassSurchargeRepository).deleteAll();
        inOrder.verify(modelRepository).deleteAll();
        inOrder.verify(colorRepository).deleteAll();
        inOrder.verify(glassRepository).deleteAll();

        ArgumentCaptor<List<Model>> modelsCaptor = listCaptor();

        verify(modelRepository).saveAll(modelsCaptor.capture());
        List<Model> savedModels = modelsCaptor.getValue();

        assertThat(savedModels).hasSize(1);
        assertThat(savedModels.getFirst().getName()).isEqualTo(model.getName());
        assertThat(savedModels.getFirst().getModelType()).isEqualTo(model.getModelType());
        assertThat(savedModels.getFirst().getBasePrice()).isEqualTo(model.getBasePrice());

        ArgumentCaptor<List<ModelColorSurcharge>> colorCaptor = listCaptor();
        verify(modelColorSurchargeRepository).saveAll(colorCaptor.capture());
        assertThat(colorCaptor.getValue()).hasSize(1);
        ModelColorSurcharge savedColorPair = colorCaptor.getValue().get(0);
        assertThat(savedColorPair.getModel().getName()).isEqualTo("Х");
        assertThat(savedColorPair.getColor().getName()).isEqualTo("Бетон серый");
        assertThat(savedColorPair.getSurchargeValue()).isEqualByComparingTo("100");

        ArgumentCaptor<List<ModelGlassSurcharge>> glassCaptor = listCaptor();
        verify(modelGlassSurchargeRepository).saveAll(glassCaptor.capture());
        assertThat(glassCaptor.getValue()).hasSize(1);
        ModelGlassSurcharge savedGlassPair = glassCaptor.getValue().get(0);
        assertThat(savedGlassPair.getModel().getName()).isEqualTo("Х");
        assertThat(savedGlassPair.getGlass().getName()).isEqualTo("Нет");
        assertThat(savedGlassPair.getSurchargeValue()).isEqualByComparingTo("100");

    }

    @Test
    void shouldSkipIncompatibleModelGlassPair() {
        ParsedModel parsedModel = new ParsedModel("Х", ModelType.NONE, BigDecimal.valueOf(1000));
        ParsedColor parsedColor = new ParsedColor("Бетон серый");
        ParsedGlass parsedGlass = new ParsedGlass("Сатин", ModelType.GLASS);
        ParsedModelColor modelColor = new ParsedModelColor(parsedModel.name(), parsedColor.name(),
                BigDecimal.valueOf(100));
        ParsedModelGlass modelGlass = new ParsedModelGlass(parsedModel.name(), parsedGlass.name(),
                BigDecimal.valueOf(100));

        Model model = new Model();
        model.setName(parsedModel.name());
        model.setModelType(parsedModel.type());
        model.setBasePrice(parsedModel.basePrice());
        Color color = new Color();
        color.setName(parsedColor.name());
        Glass glass = new Glass();
        glass.setName(parsedGlass.name());
        glass.setModelType(parsedGlass.modelType());

        ParsedPrice parsedPrice = ParsedPrice.builder()
                .models(List.of(parsedModel))
                .colors(List.of(parsedColor))
                .glasses(List.of(parsedGlass))
                .colorSurcharges(List.of(modelColor))
                .glassSurcharges(List.of(modelGlass))
                .build();

        when(modelRepository.saveAll(any())).thenReturn(List.of(model));
        when(colorRepository.saveAll(any())).thenReturn(List.of(color));
        when(glassRepository.saveAll(any())).thenReturn(List.of(glass));

        pricePersistenceService.replaceAll(parsedPrice);


        ArgumentCaptor<List<ModelGlassSurcharge>> captor = listCaptor();
        verify(modelGlassSurchargeRepository).saveAll(captor.capture());
        assertThat(captor.getValue()).isEmpty();

    }

    @Test
    void shouldThrow_whenModelNotFound() {
        ParsedModel parsedModel = new ParsedModel("Х", ModelType.NONE, BigDecimal.valueOf(1000));
        ParsedColor parsedColor = new ParsedColor("Бетон серый");
        ParsedGlass parsedGlass = new ParsedGlass("Нет", ModelType.NONE);
        ParsedModelColor modelColor = new ParsedModelColor(parsedModel.name(), parsedColor.name(),
                BigDecimal.valueOf(100));
        ParsedModelGlass modelGlass = new ParsedModelGlass(parsedModel.name(), parsedGlass.name(),
                BigDecimal.valueOf(100));

        Color color = new Color();
        color.setName(parsedColor.name());
        Glass glass = new Glass();
        glass.setName(parsedGlass.name());
        glass.setModelType(parsedGlass.modelType());

        ParsedPrice parsedPrice = ParsedPrice.builder()
                .models(List.of(parsedModel))
                .colors(List.of(parsedColor))
                .glasses(List.of(parsedGlass))
                .colorSurcharges(List.of(modelColor))
                .glassSurcharges(List.of(modelGlass))
                .build();

        when(modelRepository.saveAll(any())).thenReturn(List.of());
        when(colorRepository.saveAll(any())).thenReturn(List.of(color));
        when(glassRepository.saveAll(any())).thenReturn(List.of(glass));

        assertThatExceptionOfType(PriceImportException.class)
                .isThrownBy(() -> pricePersistenceService.replaceAll(parsedPrice))
                .withMessageContaining("Модель не найдена");
    }

    @Test
    void shouldThrow_whenColorNotFound() {
        ParsedModel parsedModel = new ParsedModel("Х", ModelType.NONE, BigDecimal.valueOf(1000));
        ParsedColor parsedColor = new ParsedColor("Бетон серый");
        ParsedGlass parsedGlass = new ParsedGlass("Нет", ModelType.NONE);
        ParsedModelColor modelColor = new ParsedModelColor(parsedModel.name(), parsedColor.name(),
                BigDecimal.valueOf(100));
        ParsedModelGlass modelGlass = new ParsedModelGlass(parsedModel.name(), parsedGlass.name(),
                BigDecimal.valueOf(100));
        Model model = new Model();
        model.setName(parsedModel.name());
        model.setModelType(parsedModel.type());
        model.setBasePrice(parsedModel.basePrice());
        Glass glass = new Glass();
        glass.setName(parsedGlass.name());
        glass.setModelType(parsedGlass.modelType());

        ParsedPrice parsedPrice = ParsedPrice.builder()
                .models(List.of(parsedModel))
                .colors(List.of(parsedColor))
                .glasses(List.of(parsedGlass))
                .colorSurcharges(List.of(modelColor))
                .glassSurcharges(List.of(modelGlass))
                .build();

        when(modelRepository.saveAll(any())).thenReturn(List.of(model));
        when(colorRepository.saveAll(any())).thenReturn(List.of());
        when(glassRepository.saveAll(any())).thenReturn(List.of(glass));

        assertThatExceptionOfType(PriceImportException.class)
                .isThrownBy(() -> pricePersistenceService.replaceAll(parsedPrice))
                .withMessageContaining("Цвет не найден");
    }

    @Test
    void shouldThrow_whenGlassNotFound() {
        ParsedModel parsedModel = new ParsedModel("Х", ModelType.NONE, BigDecimal.valueOf(1000));
        ParsedColor parsedColor = new ParsedColor("Бетон серый");
        ParsedGlass parsedGlass = new ParsedGlass("Нет", ModelType.NONE);
        ParsedModelColor modelColor = new ParsedModelColor(parsedModel.name(), parsedColor.name(),
                BigDecimal.valueOf(100));
        ParsedModelGlass modelGlass = new ParsedModelGlass(parsedModel.name(), parsedGlass.name(),
                BigDecimal.valueOf(100));
        Model model = new Model();
        model.setName(parsedModel.name());
        model.setModelType(parsedModel.type());
        model.setBasePrice(parsedModel.basePrice());
        Color color = new Color();
        color.setName(parsedColor.name());

        ParsedPrice parsedPrice = ParsedPrice.builder()
                .models(List.of(parsedModel))
                .colors(List.of(parsedColor))
                .glasses(List.of(parsedGlass))
                .colorSurcharges(List.of(modelColor))
                .glassSurcharges(List.of(modelGlass))
                .build();

        when(modelRepository.saveAll(any())).thenReturn(List.of(model));
        when(colorRepository.saveAll(any())).thenReturn(List.of(color));
        when(glassRepository.saveAll(any())).thenReturn(List.of());

        assertThatExceptionOfType(PriceImportException.class)
                .isThrownBy(() -> pricePersistenceService.replaceAll(parsedPrice))
                .withMessageContaining("Стекло не найдено");
    }

    @SuppressWarnings("unchecked")
    private static <T> ArgumentCaptor<List<T>> listCaptor() {
        return ArgumentCaptor.forClass(List.class);
    }
}
