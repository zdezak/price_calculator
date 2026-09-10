package com.zdezak.price_calculator.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.zdezak.price_calculator.domain.entity.Model;

@Repository
public interface ModelRepository extends JpaRepository<Model, Long> {

}
