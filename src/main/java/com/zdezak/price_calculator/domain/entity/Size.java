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
@Table(name = "sizes")
@AllArgsConstructor
@NoArgsConstructor
public class Size {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "size_id")
    private Long id;

    @Column(name = "size_min_heigth")
    private int minHeight;

    @Column(name = "size_max_heigth")
    private int maxHeight;

    @Column(name = "size_min_width")
    private int minWidth;

    @Column(name = "size_max_width")
    private int maxWidth;

    @Column(name = "size_surcharge_value")
    private int surchargeValue;

    @Column(name = "size_surcharge_type")
    private SurchargeType surchargeType;

}
