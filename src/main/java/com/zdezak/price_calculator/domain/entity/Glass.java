package com.zdezak.price_calculator.domain.entity;

import com.zdezak.price_calculator.domain.ModelType;
import com.zdezak.price_calculator.domain.SurchargeType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@Table(name = "glasses")
@AllArgsConstructor
@NoArgsConstructor
public class Glass {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "glass_id")
    private Long id;

    @Column(name = "glass_name")
    private String name;

    @Column(name = "glass_model_type")
    private ModelType modelType;

    @Column(name = "glass_surcharge_value")
    private int surchargeValue;

    @Column(name = "glass_surcharge_type")
    private SurchargeType surchargeType;

}
