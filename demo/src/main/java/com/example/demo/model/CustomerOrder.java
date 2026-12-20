package com.example.demo.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class CustomerOrder {
    private Long id;
    private Long vehicleId;
    private String vehicleInfo;
    private String customerName;
    private String customerPhone;
    private String orderType; // RESERVE or BUY
    private String status;    // PENDING, APPROVED, CANCELLED
    private LocalDateTime createdAt;

    public CustomerOrder() {
    }

    public CustomerOrder(Long id, Long vehicleId, String customerName, String customerPhone,
                         String orderType, String status, LocalDateTime createdAt) {
        this.id = id;
        this.vehicleId = vehicleId;
        this.customerName = customerName;
        this.customerPhone = customerPhone;
        this.orderType = orderType;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getVehicleId() { return vehicleId; }
    public void setVehicleId(Long vehicleId) { this.vehicleId = vehicleId; }

    public String getVehicleInfo() { return vehicleInfo; }
    public void setVehicleInfo(String vehicleInfo) { this.vehicleInfo = vehicleInfo; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getCustomerPhone() { return customerPhone; }
    public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }

    public String getOrderType() { return orderType; }
    public void setOrderType(String orderType) { this.orderType = orderType; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CustomerOrder that)) return false;
        return Objects.equals(id, that.id) && Objects.equals(vehicleId, that.vehicleId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, vehicleId);
    }

    @Override
    public String toString() {
        return "CustomerOrder{id=" + id + ", vehicleId=" + vehicleId + ", customerName='" + customerName
                + "', orderType='" + orderType + "', status='" + status + "'}";
    }
}
