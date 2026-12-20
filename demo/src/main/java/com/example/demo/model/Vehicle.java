package com.example.demo.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Vehicle {
    private Long id;
    private String brand;
    private String model;
    private int productionYear;
    private double price;
    private String status;
    private Long dealerId;
    private String dealerName;
    private List<Feature> features = new ArrayList<>();
    private List<Long> featureIds = new ArrayList<>();

    public Vehicle() {
    }

    public Vehicle(Long id, String brand, String model, int productionYear, double price, String status, Long dealerId) {
        this.id = id;
        this.brand = brand;
        this.model = model;
        this.productionYear = productionYear;
        this.price = price;
        this.status = status;
        this.dealerId = dealerId;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public int getProductionYear() { return productionYear; }
    public void setProductionYear(int productionYear) { this.productionYear = productionYear; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Long getDealerId() { return dealerId; }
    public void setDealerId(Long dealerId) { this.dealerId = dealerId; }

    public String getDealerName() { return dealerName; }
    public void setDealerName(String dealerName) { this.dealerName = dealerName; }

    public List<Feature> getFeatures() { return features; }
    public void setFeatures(List<Feature> features) {
        this.features = features != null ? features : new ArrayList<>();
    }

    public List<Long> getFeatureIds() { return featureIds; }
    public void setFeatureIds(List<Long> featureIds) {
        this.featureIds = featureIds != null ? featureIds : new ArrayList<>();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Vehicle vehicle)) return false;
        return productionYear == vehicle.productionYear
                && Double.compare(price, vehicle.price) == 0
                && Objects.equals(id, vehicle.id)
                && Objects.equals(brand, vehicle.brand)
                && Objects.equals(model, vehicle.model);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, brand, model, productionYear, price);
    }

    @Override
    public String toString() {
        return "Vehicle{id=" + id + ", brand='" + brand + "', model='" + model + "', year=" + productionYear
                + ", price=" + price + ", status='" + status + "', dealerId=" + dealerId + "}";
    }
}
