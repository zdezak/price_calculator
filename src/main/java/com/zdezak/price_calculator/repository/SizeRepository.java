package com.zdezak.price_calculator.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.zdezak.price_calculator.domain.entity.Size;

@Repository
public interface SizeRepository extends JpaRepository<Size, Long> {

}
