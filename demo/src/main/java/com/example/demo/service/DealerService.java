package com.example.demo.service;

import com.example.demo.exception.InvalidRequestException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.model.Dealer;
import com.example.demo.repository.DealerRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DealerService {

    private final DealerRepository dealerRepository;

    public DealerService(DealerRepository dealerRepository) {
        this.dealerRepository = dealerRepository;
    }

    public List<Dealer> getAll() {
        return dealerRepository.findAll();
    }

    public Dealer getById(Long id) {
        return dealerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Dealer not found with id: " + id));
    }

    public Dealer create(Dealer dealer) {
        if (dealer.getName() == null || dealer.getName().isBlank()) {
            throw new InvalidRequestException("Dealer name cannot be empty");
        }
        if (dealer.getCity() == null || dealer.getCity().isBlank()) {
            throw new InvalidRequestException("Dealer city cannot be empty");
        }
        if (dealer.getPhone() == null || dealer.getPhone().isBlank()) {
            throw new InvalidRequestException("Dealer phone cannot be empty");
        }
        dealer.setName(dealer.getName().trim());
        dealer.setCity(dealer.getCity().trim());
        dealer.setPhone(dealer.getPhone().trim());
        return dealerRepository.save(dealer);
    }

    public void delete(Long id) {
        if (!dealerRepository.deleteById(id)) {
            throw new ResourceNotFoundException("Dealer not found with id: " + id);
        }
    }
}
