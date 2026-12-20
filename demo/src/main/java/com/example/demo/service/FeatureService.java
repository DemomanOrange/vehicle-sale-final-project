package com.example.demo.service;

import com.example.demo.exception.InvalidRequestException;
import com.example.demo.model.Feature;
import com.example.demo.repository.FeatureRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FeatureService {

    private final FeatureRepository featureRepository;

    public FeatureService(FeatureRepository featureRepository) {
        this.featureRepository = featureRepository;
    }

    public List<Feature> getAll() {
        return featureRepository.findAll();
    }

    public Feature create(Feature feature) {
        if (feature.getName() == null || feature.getName().isBlank()) {
            throw new InvalidRequestException("Feature name cannot be empty");
        }
        feature.setName(feature.getName().trim());
        return featureRepository.save(feature);
    }
}
