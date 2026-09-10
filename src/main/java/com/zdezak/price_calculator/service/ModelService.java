package com.zdezak.price_calculator.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.zdezak.price_calculator.domain.entity.Model;
import com.zdezak.price_calculator.repository.ModelRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ModelService {

    private final ModelRepository modelRepository;

    public List<Model> getAll() {
        return  modelRepository.findAll();
    }
}
