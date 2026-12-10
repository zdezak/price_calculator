package com.zdezak.price_calculator.domain.entity;

import java.math.BigDecimal;

import com.zdezak.price_calculator.domain.ModelType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@Table(name = "models")
@NoArgsConstructor
public class Model {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "model_id")
    private Long id;

    @Column(name = "model_name", unique = true, nullable = false)
    private String name;

    @Column(name = "model_type", nullable = false)
    @Enumerated(value = EnumType.STRING)
    private ModelType modelType;

    @Column(name = "model_base_price", precision = 10, scale = 2, nullable = false)
    private BigDecimal basePrice;

}
