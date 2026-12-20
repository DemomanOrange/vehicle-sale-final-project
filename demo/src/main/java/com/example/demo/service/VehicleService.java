package com.example.demo.service;

import com.example.demo.exception.InvalidRequestException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.model.Vehicle;
import com.example.demo.repository.DealerRepository;
import com.example.demo.repository.FeatureRepository;
import com.example.demo.repository.VehicleRepository;
import org.springframework.stereotype.Service;

import java.time.Year;
import java.util.List;
import java.util.Set;

@Service
public class VehicleService {

    private static final Set<String> VALID_STATUSES = Set.of("AVAILABLE", "RESERVED", "SOLD");

    private final VehicleRepository vehicleRepository;
    private final DealerRepository dealerRepository;
    private final FeatureRepository featureRepository;

    public VehicleService(VehicleRepository vehicleRepository,
                          DealerRepository dealerRepository,
                          FeatureRepository featureRepository) {
        this.vehicleRepository = vehicleRepository;
        this.dealerRepository = dealerRepository;
        this.featureRepository = featureRepository;
    }

    public List<Vehicle> getAll(String search, String status, Long dealerId) {
        if (status != null && !status.isBlank() && !VALID_STATUSES.contains(status.trim().toUpperCase())) {
            throw new InvalidRequestException("Invalid status filter: " + status);
        }
        return vehicleRepository.findAll(search, status, dealerId);
    }

    public Vehicle getById(Long id) {
        return vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + id));
    }

    public Vehicle create(Vehicle vehicle) {
        validateVehicle(vehicle);
        Vehicle saved = vehicleRepository.save(vehicle);
        if (vehicle.getFeatureIds() != null && !vehicle.getFeatureIds().isEmpty()) {
            validateFeatureIds(vehicle.getFeatureIds());
            vehicleRepository.replaceVehicleFeatures(saved.getId(), vehicle.getFeatureIds());
        }
        return getById(saved.getId());
    }

    public Vehicle update(Long id, Vehicle vehicle) {
        getById(id); // ensure exists
        validateVehicle(vehicle);
        vehicleRepository.update(id, vehicle);
        if (vehicle.getFeatureIds() != null) {
            validateFeatureIds(vehicle.getFeatureIds());
            vehicleRepository.replaceVehicleFeatures(id, vehicle.getFeatureIds());
        }
        return getById(id);
    }

    public void delete(Long id) {
        if (!vehicleRepository.deleteById(id)) {
            throw new ResourceNotFoundException("Vehicle not found with id: " + id);
        }
    }

    private void validateVehicle(Vehicle vehicle) {
        if (vehicle == null) {
            throw new InvalidRequestException("Vehicle payload is required");
        }
        if (vehicle.getBrand() == null || vehicle.getBrand().isBlank()) {
            throw new InvalidRequestException("Brand cannot be empty");
        }
        if (vehicle.getModel() == null || vehicle.getModel().isBlank()) {
            throw new InvalidRequestException("Model cannot be empty");
        }
        int currentYear = Year.now().getValue();
        if (vehicle.getProductionYear() < 1886 || vehicle.getProductionYear() > currentYear + 1) {
            throw new InvalidRequestException("Production year must be between 1886 and " + (currentYear + 1));
        }
        if (vehicle.getPrice() <= 0) {
            throw new InvalidRequestException("Price must be greater than zero");
        }
        String status = vehicle.getStatus() == null || vehicle.getStatus().isBlank()
                ? "AVAILABLE"
                : vehicle.getStatus().trim().toUpperCase();
        if (!VALID_STATUSES.contains(status)) {
            throw new InvalidRequestException("Status must be one of: AVAILABLE, RESERVED, SOLD");
        }
        vehicle.setStatus(status);
        vehicle.setBrand(vehicle.getBrand().trim());
        vehicle.setModel(vehicle.getModel().trim());

        if (vehicle.getDealerId() != null) {
            dealerRepository.findById(vehicle.getDealerId())
                    .orElseThrow(() -> new InvalidRequestException("Dealer not found with id: " + vehicle.getDealerId()));
        }
    }

    private void validateFeatureIds(List<Long> featureIds) {
        for (Long fid : featureIds) {
            featureRepository.findById(fid)
                    .orElseThrow(() -> new InvalidRequestException("Feature not found with id: " + fid));
        }
    }
}
