package com.zdezak.price_calculator.config;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.zdezak.price_calculator.domain.ModelType;
import com.zdezak.price_calculator.domain.entity.Color;
import com.zdezak.price_calculator.domain.entity.Glass;
import com.zdezak.price_calculator.domain.entity.Model;
import com.zdezak.price_calculator.domain.entity.ModelColorSurcharge;
import com.zdezak.price_calculator.domain.entity.ModelGlassSurcharge;
import com.zdezak.price_calculator.repository.ColorRepository;
import com.zdezak.price_calculator.repository.GlassRepository;
import com.zdezak.price_calculator.repository.ModelColorSurchargeRepository;
import com.zdezak.price_calculator.repository.ModelGlassSurchargeRepository;
import com.zdezak.price_calculator.repository.ModelRepository;
import com.zdezak.price_calculator.repository.SizeRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

        private final ColorRepository colorRepository;
        private final GlassRepository glassRepository;
        private final ModelRepository modelRepository;
        private final SizeRepository sizeRepository;
        private final ModelColorSurchargeRepository modelColorSurchargeRepository;
        private final ModelGlassSurchargeRepository modelGlassSurchargeRepository;

        @Override
        public void run(String... args) throws Exception {
                if (modelRepository.count() > 0
                                || colorRepository.count() > 0
                                || glassRepository.count() > 0
                                || sizeRepository.count() > 0) {
                        return;
                }
                Model modelX = createModel("Х", new BigDecimal(1000), ModelType.NONE);
                Model model1X = createModel("1Х", new BigDecimal(1000), ModelType.GLASS);
                Model modelF2A = createModel("Ф2А", new BigDecimal(2000), ModelType.NONE);
                Model modelF8 = createModel("Ф8", new BigDecimal(2000), ModelType.GLASS);
                Model model17XO = createModel("17ХО", new BigDecimal(3000), ModelType.MIRROR);

                Color light = createColor("Бетон светлый");
                Color mokko = createColor("Мокко");
                Color white = createColor("Санторини белый");

                Glass satin = createGlass("Сатин", ModelType.GLASS);
                Glass noneGlass = createGlass("Нет", ModelType.NONE);
                Glass grafit = createGlass("Графит", ModelType.GLASS);
                Glass mirror = createGlass("Зеркало", ModelType.MIRROR);

                List<Model> models = List.of(modelX, model1X, modelF2A, modelF8, model17XO);
                linkColorSurcharge(models, light, BigDecimal.ZERO);
                linkColorSurcharge(models, mokko, BigDecimal.ZERO);
                linkColorSurcharge(models, white, new BigDecimal(100));

                linkGlassSurcharge(modelX, noneGlass, BigDecimal.ZERO);
                linkGlassSurcharge(modelF2A, noneGlass, BigDecimal.ZERO);
                linkGlassSurcharge(model1X, satin, BigDecimal.ZERO);
                linkGlassSurcharge(model1X, grafit, new BigDecimal(100));
                linkGlassSurcharge(modelF8, satin, BigDecimal.ZERO);
                linkGlassSurcharge(modelF8, grafit, BigDecimal.ZERO);
                linkGlassSurcharge(model17XO, mirror, BigDecimal.ZERO);

        }

        private Model createModel(String name, BigDecimal basePrice, ModelType modelType) {
                Model model = new Model();
                model.setBasePrice(basePrice);
                model.setName(name);
                model.setModelType(modelType);
                return modelRepository.save(model);
        }

        private Color createColor(String name) {
                Color color = new Color();
                color.setName(name);
                return colorRepository.save(color);
        }

        private Glass createGlass(String name, ModelType modelType) {
                Glass glass = new Glass();
                glass.setName(name);
                glass.setModelType(modelType);
                return glassRepository.save(glass);
        }

        private void linkColorSurcharge(List<Model> models, Color color, BigDecimal value) {
                for (Model model : models) {
                        ModelColorSurcharge surcharge = new ModelColorSurcharge();
                        surcharge.setModel(model);
                        surcharge.setColor(color);
                        surcharge.setSurchargeValue(value);
                        modelColorSurchargeRepository.save(surcharge);
                }
        }

        private void linkGlassSurcharge(Model model, Glass glass, BigDecimal value) {
                ModelGlassSurcharge surcharge = new ModelGlassSurcharge();
                surcharge.setModel(model);
                surcharge.setGlass(glass);
                surcharge.setSurchargeValue(value);
                modelGlassSurchargeRepository.save(surcharge);
        }
}
