package com.example.demo.repository;

import com.example.demo.model.Feature;

import java.util.List;
import java.util.Optional;

public interface FeatureRepository {
    List<Feature> findAll();
    Optional<Feature> findById(Long id);
    Feature save(Feature feature);
}
