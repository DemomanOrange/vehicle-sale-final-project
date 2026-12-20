package com.example.demo.repository;

import com.example.demo.model.Feature;
import com.example.demo.model.Vehicle;

import java.util.List;
import java.util.Optional;

public interface VehicleRepository {
    List<Vehicle> findAll(String search, String status, Long dealerId);
    Optional<Vehicle> findById(Long id);
    Vehicle save(Vehicle vehicle);
    boolean update(Long id, Vehicle vehicle);
    boolean deleteById(Long id);
    void updateStatus(Long id, String status);
    List<Feature> findFeaturesByVehicleId(Long vehicleId);
    void replaceVehicleFeatures(Long vehicleId, List<Long> featureIds);
}
