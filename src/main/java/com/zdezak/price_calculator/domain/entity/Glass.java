package com.zdezak.price_calculator.domain.entity;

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
@Table(name = "glasses")
@NoArgsConstructor
public class Glass {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "glass_id")
    private Long id;

    @Column(name = "glass_name", unique = true, nullable = false)
    private String name;

    @Column(name = "glass_model_type", nullable = false)
    @Enumerated(value = EnumType.STRING)
    private ModelType modelType;

}
