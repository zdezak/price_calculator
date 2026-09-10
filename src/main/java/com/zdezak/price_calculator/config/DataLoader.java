
package com.zdezak.price_calculator.config;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.zdezak.price_calculator.domain.ModelType;
import com.zdezak.price_calculator.domain.SurchargeType;
import com.zdezak.price_calculator.domain.entity.Color;
import com.zdezak.price_calculator.domain.entity.Glass;
import com.zdezak.price_calculator.domain.entity.Model;
import com.zdezak.price_calculator.domain.entity.Size;
import com.zdezak.price_calculator.repository.ColorRepository;
import com.zdezak.price_calculator.repository.GlassRepository;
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

        @Override
        public void run(String... args) throws Exception {
                if (modelRepository.count() > 0
                                || colorRepository.count() > 0
                                || glassRepository.count() > 0
                                || sizeRepository.count() > 0) {
                        return;
                }
                
                List<Color> colors = List.of(
                                new Color(null, "Бетон светлый", 0, SurchargeType.FIXED),
                                new Color(null, "Мокко", 0, SurchargeType.FIXED),
                                new Color(null, "Санторини белый", 0, SurchargeType.FIXED));

                colorRepository.saveAll(colors);

                List<Glass> glasses = List.of(
                                new Glass(null, "Сатин", ModelType.GLASS, 0, SurchargeType.FIXED),
                                new Glass(null, "Нет", ModelType.NONE, 0, SurchargeType.FIXED),
                                new Glass(null, "Графит", ModelType.GLASS, 500, SurchargeType.FIXED));

                glassRepository.saveAll(glasses);

                List<Model> models = List.of(
                                new Model(null, "Х", ModelType.NONE, 1000),
                                new Model(null, "1Х", ModelType.GLASS, 1000),
                                new Model(null, "2Х", ModelType.GLASS, 1000));

                modelRepository.saveAll(models);
        }
}
