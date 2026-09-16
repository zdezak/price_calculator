package com.zdezak.price_calculator.domain.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter 
@Setter
@Entity
@Table(name = "model_glass_surcharge", uniqueConstraints = @UniqueConstraint(columnNames = { "model_id", "glass_id" }))
@NoArgsConstructor
public class ModelGlassSurcharge {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "model_id", nullable = false)
    private Model model;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "glass_id", nullable = false)
    private Glass glass;

    @Column(name = "glass_surcharge_value", precision = 10, scale = 2)
    private BigDecimal surchargeValue;

}
