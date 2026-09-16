package com.zdezak.price_calculator.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.zdezak.price_calculator.domain.entity.ModelColorSurcharge;

public interface ModelColorSurchargeRepository extends JpaRepository<ModelColorSurcharge, Long> {

    Optional<ModelColorSurcharge> findByModelIdAndColorId(Long modelId, Long colorId);
    
}
