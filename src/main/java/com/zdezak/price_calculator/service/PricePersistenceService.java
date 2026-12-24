package com.zdezak.price_calculator.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PricePersistenceService {

    private final ModelRepository modelRepository;
    private final ColorRepository colorRepository;
    private final GlassRepository glassRepository;
    private final ModelColorSurchargeRepository modelColorSurchargeRepository;
    private final ModelGlassSurchargeRepository modelGlassSurchargeRepository;

    private static final Logger log = LoggerFactory.getLogger(PricePersistenceService.class);

    @Transactional
    public void replaceAll(ParsedPrice parsed) {
        validateUnique(parsed);
        // TODO: validate semantics before deleteAll/inserts (TECH_DEBT.md, "Валидация до вставок")
        deleteAll();
        List<Model> models = saveModels(parsed.getModels());
        List<Color> colors = saveColors(parsed.getColors());
        List<Glass> glasses = saveGlasses(parsed.getGlasses());
        saveColorSurcharges(parsed.getColorSurcharges(), models, colors);
        saveGlassSurcharges(parsed.getGlassSurcharges(), models, glasses);
    }

    private void deleteAll() {
        modelColorSurchargeRepository.deleteAllInBatch();
        modelGlassSurchargeRepository.deleteAllInBatch();
        modelRepository.deleteAllInBatch();
        colorRepository.deleteAllInBatch();
        glassRepository.deleteAllInBatch();
    }

    private List<Model> saveModels(List<ParsedModel> parsedModels) {
        List<Model> models = new ArrayList<>();

        for (ParsedModel parsedModel : parsedModels) {
            Model model = new Model();
            model.setName(parsedModel.name());
            model.setModelType(parsedModel.type());
            model.setBasePrice(parsedModel.basePrice());
            models.add(model);
        }

        return modelRepository.saveAll(models);
    }

    private List<Color> saveColors(List<ParsedColor> parsedColors) {
        List<Color> colors = new ArrayList<>();

        for (ParsedColor parsedColor : parsedColors) {
            Color color = new Color();
            color.setName(parsedColor.name());
            colors.add(color);
        }

        return colorRepository.saveAll(colors);
    }

    private List<Glass> saveGlasses(List<ParsedGlass> parsedGlasses) {
        List<Glass> glasses = new ArrayList<>();

        for (ParsedGlass parsedGlass : parsedGlasses) {
            Glass glass = new Glass();
            glass.setName(parsedGlass.name());
            glass.setModelType(parsedGlass.modelType());
            glasses.add(glass);
        }

        return glassRepository.saveAll(glasses);

    }

    private void saveColorSurcharges(List<ParsedModelColor> modelColors, List<Model> models, List<Color> colors) {

        List<ModelColorSurcharge> colorSurcharges = new ArrayList<>();

        Map<String, Model> modelMap = models.stream().collect(Collectors.toMap(Model::getName, (model) -> model));
        Map<String, Color> colorMap = colors.stream().collect(Collectors.toMap(Color::getName, (color) -> color));

        for (ParsedModelColor modelColor : modelColors) {
            Model model = modelMap.get(modelColor.modelName());
            Color color = colorMap.get(modelColor.colorName());
            ModelColorSurcharge entity = new ModelColorSurcharge();

            if (model == null) {
                throw new PriceImportException(
                        String.format("Модель не найдена для пары: Модель = %s, Цвет = %s",
                                modelColor.modelName(), modelColor.colorName()));
            }
            if (color == null) {
                throw new PriceImportException(
                        String.format("Цвет не найден для пары: Модель = %s, Цвет = %s",
                                modelColor.modelName(), modelColor.colorName()));
            }
            entity.setModel(model);
            entity.setColor(color);
            entity.setSurchargeValue(modelColor.surcharge());

            colorSurcharges.add(entity);
        }

        modelColorSurchargeRepository.saveAll(colorSurcharges);
    }

    private void saveGlassSurcharges(List<ParsedModelGlass> modelGlasses, List<Model> models, List<Glass> glasses) {
        List<ModelGlassSurcharge> glassSurcharges = new ArrayList<>();
        int skipped = 0;

        Map<String, Model> modelMap = models.stream().collect(Collectors.toMap(Model::getName, (model) -> model));
        Map<String, Glass> glassMap = glasses.stream().collect(Collectors.toMap(Glass::getName, (glass) -> glass));

        for (ParsedModelGlass modelGlass : modelGlasses) {
            Model model = modelMap.get(modelGlass.modelName());
            Glass glass = glassMap.get(modelGlass.glassName());
            ModelGlassSurcharge entity = new ModelGlassSurcharge();

            if (model == null) {
                throw new PriceImportException(
                        String.format("Модель не найдена для пары: Модель = %s, Стекло = %s",
                                modelGlass.modelName(), modelGlass.glassName()));
            }
            if (glass == null) {
                throw new PriceImportException(
                        String.format("Стекло не найдено для пары: Модель = %s, Стекло = %s",
                                modelGlass.modelName(), modelGlass.glassName()));
            }
            if (!model.getModelType().equals(glass.getModelType())) {
                log.warn("Skipping incompatible pair: model '{}' ({}) + glass '{}' ({})",
                        model.getName(),
                        model.getModelType(),
                        glass.getName(),
                        glass.getModelType());
                skipped++;
                continue;
            }

            entity.setModel(model);
            entity.setGlass(glass);
            entity.setSurchargeValue(modelGlass.surcharge());
            glassSurcharges.add(entity);
        }
        log.info("Saved {} glass surcharge pairs, skipped {} incompatible", glassSurcharges.size(), skipped);
        modelGlassSurchargeRepository.saveAll(glassSurcharges);
    }

    private void validateUnique(ParsedPrice parsedPrice) {
        assertNoDuplicates(parsedPrice.getModels(), ParsedModel::name, "Модели");
        assertNoDuplicates(parsedPrice.getColors(), ParsedColor::name, "Цвета");
        assertNoDuplicates(parsedPrice.getGlasses(), ParsedGlass::name, "Стекла");
        assertNoDuplicates(parsedPrice.getColorSurcharges(),
                modelColor -> new ModelColorKey(modelColor.modelName(), modelColor.colorName()), "Наценка на цвет");
        assertNoDuplicates(parsedPrice.getGlassSurcharges(),
                modelGlass -> new ModelGlassKey(modelGlass.modelName(), modelGlass.glassName()), "Наценка на стекло");
    }

    private <T, K> void assertNoDuplicates(List<T> items, Function<T, K> keyExtractor, String sheetName) {
        Map<K, Long> counts = items.stream()
                .collect(Collectors.groupingBy(keyExtractor, Collectors.counting()));
        Set<K> duplicates = counts.entrySet().stream()
                .filter(e -> e.getValue() > 1)
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());
        if (!duplicates.isEmpty()) {
            throw new PriceImportException(
                    String.format("Есть дубликаты на листе '%s': %s", sheetName, duplicates));
        }
    }

    private record ModelColorKey(String model, String color) {
    }

    private record ModelGlassKey(String model, String glass) {
    }

}
