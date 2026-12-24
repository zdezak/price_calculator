package com.zdezak.price_calculator.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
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
        private ModelRepository modelRepository;
        @Mock
        private ColorRepository colorRepository;
        @Mock
        private GlassRepository glassRepository;
        @Mock
        private ModelColorSurchargeRepository modelColorSurchargeRepository;
        @Mock
        private ModelGlassSurchargeRepository modelGlassSurchargeRepository;

        private static final ParsedModel MODEL_X = new ParsedModel("Х", ModelType.NONE, BigDecimal.valueOf(1000));
        private static final ParsedModel MODEL_X_EXPENSIVE = new ParsedModel("Х", ModelType.NONE,
                        BigDecimal.valueOf(1500));
        private static final ParsedColor COLOR_BETON = new ParsedColor("Бетон серый");
        private static final ParsedGlass GLASS_NONE = new ParsedGlass("Нет", ModelType.NONE);
        private static final ParsedGlass GLASS_SATIN = new ParsedGlass("Сатин", ModelType.GLASS);

        @InjectMocks
        PricePersistenceService pricePersistenceService;

        @Test
        void shouldPersistCompatiblePair() {
                ParsedPrice parsedPrice = buildParsedPrice(List.of(MODEL_X), List.of(COLOR_BETON), List.of(GLASS_NONE),
                                toBigDecimal("100"),
                                toBigDecimal("100"));

                Model model = fromParsedModel(MODEL_X);
                Color color = fromParsedColor(COLOR_BETON);
                Glass glass = fromParsedGlass(GLASS_NONE);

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

                inOrder.verify(modelColorSurchargeRepository).deleteAllInBatch();
                inOrder.verify(modelGlassSurchargeRepository).deleteAllInBatch();
                inOrder.verify(modelRepository).deleteAllInBatch();
                inOrder.verify(colorRepository).deleteAllInBatch();
                inOrder.verify(glassRepository).deleteAllInBatch();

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
                ParsedPrice parsedPrice = buildParsedPrice(List.of(MODEL_X), List.of(COLOR_BETON), List.of(GLASS_SATIN),
                                toBigDecimal("100"),
                                toBigDecimal("100"));

                Model model = fromParsedModel(MODEL_X);
                Color color = fromParsedColor(COLOR_BETON);
                Glass glass = fromParsedGlass(GLASS_SATIN);

                when(modelRepository.saveAll(any())).thenReturn(List.of(model));
                when(colorRepository.saveAll(any())).thenReturn(List.of(color));
                when(glassRepository.saveAll(any())).thenReturn(List.of(glass));

                pricePersistenceService.replaceAll(parsedPrice);

                ArgumentCaptor<List<ModelGlassSurcharge>> captor = listCaptor();
                verify(modelGlassSurchargeRepository).saveAll(captor.capture());
                assertThat(captor.getValue()).isEmpty();

                ArgumentCaptor<List<ModelColorSurcharge>> captorColor = listCaptor();
                verify(modelColorSurchargeRepository).saveAll(captorColor.capture());
                assertThat(captorColor.getValue()).isNotEmpty();

        }

        @Test
        void shouldThrow_whenModelNotFound() {
                ParsedPrice parsedPrice = buildParsedPrice(List.of(MODEL_X), List.of(COLOR_BETON), List.of(GLASS_NONE),
                                toBigDecimal("100"),
                                toBigDecimal("100"));

                Color color = fromParsedColor(COLOR_BETON);
                Glass glass = fromParsedGlass(GLASS_NONE);

                when(modelRepository.saveAll(any())).thenReturn(List.of());
                when(colorRepository.saveAll(any())).thenReturn(List.of(color));
                when(glassRepository.saveAll(any())).thenReturn(List.of(glass));

                assertThatExceptionOfType(PriceImportException.class)
                                .isThrownBy(() -> pricePersistenceService.replaceAll(parsedPrice))
                                .withMessageContaining("Модель не найдена");
        }

        @Test
        void shouldThrow_whenColorNotFound() {
                ParsedPrice parsedPrice = buildParsedPrice(List.of(MODEL_X), List.of(COLOR_BETON), List.of(GLASS_NONE),
                                toBigDecimal("100"),
                                toBigDecimal("100"));

                Model model = fromParsedModel(MODEL_X);
                Glass glass = fromParsedGlass(GLASS_NONE);

                when(modelRepository.saveAll(any())).thenReturn(List.of(model));
                when(colorRepository.saveAll(any())).thenReturn(List.of());
                when(glassRepository.saveAll(any())).thenReturn(List.of(glass));

                assertThatExceptionOfType(PriceImportException.class)
                                .isThrownBy(() -> pricePersistenceService.replaceAll(parsedPrice))
                                .withMessageContaining("Цвет не найден");
        }

        @Test
        void shouldThrow_whenGlassNotFound() {
                ParsedPrice parsedPrice = buildParsedPrice(List.of(MODEL_X), List.of(COLOR_BETON), List.of(GLASS_NONE),
                                toBigDecimal("100"),
                                toBigDecimal("100"));

                Model model = fromParsedModel(MODEL_X);
                Color color = fromParsedColor(COLOR_BETON);

                when(modelRepository.saveAll(any())).thenReturn(List.of(model));
                when(colorRepository.saveAll(any())).thenReturn(List.of(color));
                when(glassRepository.saveAll(any())).thenReturn(List.of());

                assertThatExceptionOfType(PriceImportException.class)
                                .isThrownBy(() -> pricePersistenceService.replaceAll(parsedPrice))
                                .withMessageContaining("Стекло не найдено");
        }

        @Test
        void shouldThrow_whenModelNotUnique() {
                ParsedPrice parsedPrice = buildParsedPrice(List.of(MODEL_X, MODEL_X_EXPENSIVE), List.of(COLOR_BETON),
                                List.of(GLASS_NONE),
                                toBigDecimal("100"),
                                toBigDecimal("100"));

                assertThatExceptionOfType(PriceImportException.class)
                                .isThrownBy(() -> pricePersistenceService.replaceAll(parsedPrice))
                                .withMessageContaining("Есть дубликаты на листе 'Модели'");
                verifyNoInteractions(modelRepository, colorRepository, glassRepository,
                                modelColorSurchargeRepository, modelGlassSurchargeRepository);
        }

        @Test
        void shouldThrow_whenColorNotUnique() {
                ParsedPrice parsedPrice = buildParsedPrice(List.of(MODEL_X), List.of(COLOR_BETON, COLOR_BETON),
                                List.of(GLASS_NONE),
                                toBigDecimal("100"),
                                toBigDecimal("100"));

                assertThatExceptionOfType(PriceImportException.class)
                                .isThrownBy(() -> pricePersistenceService.replaceAll(parsedPrice))
                                .withMessageContaining("Есть дубликаты на листе 'Цвета'");
                verifyNoInteractions(modelRepository, colorRepository, glassRepository,
                                modelColorSurchargeRepository, modelGlassSurchargeRepository);
        }

        @Test
        void shouldThrow_whenGlassNotUnique() {
                ParsedPrice parsedPrice = buildParsedPrice(List.of(MODEL_X), List.of(COLOR_BETON),
                                List.of(GLASS_NONE, GLASS_NONE), toBigDecimal("100"),
                                toBigDecimal("100"));

                assertThatExceptionOfType(PriceImportException.class)
                                .isThrownBy(() -> pricePersistenceService.replaceAll(parsedPrice))
                                .withMessageContaining("Есть дубликаты на листе 'Стекла'");
                verifyNoInteractions(modelRepository, colorRepository, glassRepository,
                                modelColorSurchargeRepository, modelGlassSurchargeRepository);
        }

        @Test
        void shouldThrow_whenModelColorNotUnique() {
                ParsedPrice parsedPrice = ParsedPrice.builder()
                                .models(List.of(MODEL_X))
                                .colors(List.of(COLOR_BETON))
                                .glasses(List.of(GLASS_NONE))
                                .colorSurcharges(List.of(
                                                new ParsedModelColor(MODEL_X.name(), COLOR_BETON.name(),
                                                                toBigDecimal("100")),
                                                new ParsedModelColor(MODEL_X.name(), COLOR_BETON.name(),
                                                                toBigDecimal("150"))))
                                .glassSurcharges(List.of(new ParsedModelGlass(MODEL_X.name(), GLASS_NONE.name(),
                                                toBigDecimal("100"))))
                                .build();

                assertThatExceptionOfType(PriceImportException.class)
                                .isThrownBy(() -> pricePersistenceService.replaceAll(parsedPrice))
                                .withMessageContaining("Есть дубликаты на листе 'Наценка на цвет'");
                verifyNoInteractions(modelRepository, colorRepository, glassRepository,
                                modelColorSurchargeRepository, modelGlassSurchargeRepository);
        }

        @Test
        void shouldThrow_whenModelGlassNotUnique() {
                ParsedPrice parsedPrice = ParsedPrice.builder()
                                .models(List.of(MODEL_X))
                                .colors(List.of(COLOR_BETON))
                                .glasses(List.of(GLASS_NONE))
                                .colorSurcharges(List.of(
                                                new ParsedModelColor(MODEL_X.name(), COLOR_BETON.name(),
                                                                toBigDecimal("100"))))
                                .glassSurcharges(List.of(
                                                new ParsedModelGlass(MODEL_X.name(), GLASS_NONE.name(),
                                                                toBigDecimal("100")),
                                                new ParsedModelGlass(MODEL_X.name(), GLASS_NONE.name(),
                                                                toBigDecimal("150"))))
                                .build();

                assertThatExceptionOfType(PriceImportException.class)
                                .isThrownBy(() -> pricePersistenceService.replaceAll(parsedPrice))
                                .withMessageContaining("Есть дубликаты на листе 'Наценка на стекло'");
                verifyNoInteractions(modelRepository, colorRepository, glassRepository,
                                modelColorSurchargeRepository, modelGlassSurchargeRepository);
        }

        private ParsedPrice buildParsedPrice(List<ParsedModel> models, List<ParsedColor> colors,
                        List<ParsedGlass> glasses,
                        BigDecimal colorSurchargeValue, BigDecimal glassSurchargeValue) {

                ParsedModelColor colorSurcharge = new ParsedModelColor(models.getFirst().name(),
                                colors.getFirst().name(), colorSurchargeValue);
                ParsedModelGlass glassSurcharge = new ParsedModelGlass(models.getFirst().name(),
                                glasses.getFirst().name(), glassSurchargeValue);

                return ParsedPrice.builder()
                                .models(models)
                                .colors(colors)
                                .glasses(glasses)
                                .colorSurcharges(List.of(colorSurcharge))
                                .glassSurcharges(List.of(glassSurcharge))
                                .build();
        }

        private BigDecimal toBigDecimal(String value) {
                return new BigDecimal(value);
        }

        @SuppressWarnings("unchecked")
        private static <T> ArgumentCaptor<List<T>> listCaptor() {
                return ArgumentCaptor.forClass(List.class);
        }

        private Model fromParsedModel(ParsedModel parsedModel) {
                Model model = new Model();
                model.setName(parsedModel.name());
                model.setModelType(parsedModel.type());
                model.setBasePrice(parsedModel.basePrice());
                return model;
        }

        private Color fromParsedColor(ParsedColor parsedColor) {
                Color color = new Color();
                color.setName(parsedColor.name());
                return color;
        }

        private Glass fromParsedGlass(ParsedGlass parsedGlass) {
                Glass glass = new Glass();
                glass.setName(parsedGlass.name());
                glass.setModelType(parsedGlass.modelType());
                return glass;
        }
}
