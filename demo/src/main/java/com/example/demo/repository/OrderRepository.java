package com.example.demo.repository;

import com.example.demo.model.CustomerOrder;

import java.util.List;
import java.util.Optional;

public interface OrderRepository {
    List<CustomerOrder> findAll();
    Optional<CustomerOrder> findById(Long id);
    CustomerOrder save(CustomerOrder order);
    boolean updateStatus(Long id, String status);
}
