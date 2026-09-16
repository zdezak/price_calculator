package com.zdezak.price_calculator.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.zdezak.price_calculator.domain.entity.ModelGlassSurcharge;

public interface ModelGlassSurchargeRepository extends JpaRepository<ModelGlassSurcharge, Long> {

    Optional<ModelGlassSurcharge> findByModelIdAndGlassId(Long modelId, Long glassId);
    
}
