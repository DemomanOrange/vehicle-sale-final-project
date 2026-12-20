package com.example.demo.service;

import com.example.demo.exception.InvalidRequestException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.model.CustomerOrder;
import com.example.demo.model.Vehicle;
import com.example.demo.repository.OrderRepository;
import com.example.demo.repository.VehicleRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class OrderService {

    private static final Set<String> VALID_TYPES = Set.of("RESERVE", "BUY");
    private static final Set<String> VALID_STATUSES = Set.of("PENDING", "APPROVED", "CANCELLED");

    private final OrderRepository orderRepository;
    private final VehicleRepository vehicleRepository;

    public OrderService(OrderRepository orderRepository, VehicleRepository vehicleRepository) {
        this.orderRepository = orderRepository;
        this.vehicleRepository = vehicleRepository;
    }

    public List<CustomerOrder> getAll() {
        return orderRepository.findAll();
    }

    public CustomerOrder createOrder(CustomerOrder order) {
        if (order.getVehicleId() == null) {
            throw new InvalidRequestException("Vehicle ID is required");
        }
        if (order.getCustomerName() == null || order.getCustomerName().isBlank()) {
            throw new InvalidRequestException("Customer name cannot be empty");
        }
        if (order.getCustomerPhone() == null || order.getCustomerPhone().isBlank()) {
            throw new InvalidRequestException("Customer phone cannot be empty");
        }

        String type = order.getOrderType() == null ? "RESERVE" : order.getOrderType().trim().toUpperCase();
        if (!VALID_TYPES.contains(type)) {
            throw new InvalidRequestException("Order type must be RESERVE or BUY");
        }

        Vehicle vehicle = vehicleRepository.findById(order.getVehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + order.getVehicleId()));

        if ("SOLD".equalsIgnoreCase(vehicle.getStatus())) {
            throw new InvalidRequestException("This vehicle is already SOLD");
        }
        if ("RESERVE".equals(type) && "RESERVED".equalsIgnoreCase(vehicle.getStatus())) {
            throw new InvalidRequestException("This vehicle is already RESERVED");
        }

        order.setCustomerName(order.getCustomerName().trim());
        order.setCustomerPhone(order.getCustomerPhone().trim());
        order.setOrderType(type);
        order.setStatus("PENDING");

        CustomerOrder saved = orderRepository.save(order);
        String nextVehicleStatus = "BUY".equals(type) ? "SOLD" : "RESERVED";
        vehicleRepository.updateStatus(vehicle.getId(), nextVehicleStatus);

        return orderRepository.findById(saved.getId()).orElse(saved);
    }

    public CustomerOrder updateOrderStatus(Long id, String newStatus) {
        CustomerOrder order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));

        String status = newStatus == null ? "" : newStatus.trim().toUpperCase();
        if (!VALID_STATUSES.contains(status)) {
            throw new InvalidRequestException("Order status must be PENDING, APPROVED, or CANCELLED");
        }

        orderRepository.updateStatus(id, status);

        if ("CANCELLED".equals(status)) {
            vehicleRepository.updateStatus(order.getVehicleId(), "AVAILABLE");
        } else if ("APPROVED".equals(status)) {
            String vStatus = "BUY".equalsIgnoreCase(order.getOrderType()) ? "SOLD" : "RESERVED";
            vehicleRepository.updateStatus(order.getVehicleId(), vStatus);
        }

        return orderRepository.findById(id).orElse(order);
    }
}
