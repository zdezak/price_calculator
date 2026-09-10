package com.zdezak.price_calculator.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.zdezak.price_calculator.domain.ModelType;
import com.zdezak.price_calculator.domain.entity.Glass;

@Repository
public interface GlassRepository extends JpaRepository<Glass, Long> {

    public List<Glass> findAllByModelType(ModelType modelType);
    
}
