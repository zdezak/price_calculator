package com.zdezak.price_calculator.domain.entity;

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
@Table(name = "colors")
@AllArgsConstructor
@NoArgsConstructor
public class Color {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "color_id")
    private Long id;

    @Column(name = "color_name")
    private String name;

    @Column(name = "color_surcharge_value")
    private int surchargeValue;

    @Column(name = "color_surcharge_type")
    private SurchargeType surchargeType;

}
