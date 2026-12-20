package com.example.demo.repository;

import com.example.demo.model.Dealer;

import java.util.List;
import java.util.Optional;

public interface DealerRepository {
    List<Dealer> findAll();
    Optional<Dealer> findById(Long id);
    Dealer save(Dealer dealer);
    boolean deleteById(Long id);
}
