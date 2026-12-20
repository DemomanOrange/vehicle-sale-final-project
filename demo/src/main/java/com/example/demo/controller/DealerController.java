package com.example.demo.controller;

import com.example.demo.model.Dealer;
import com.example.demo.service.DealerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dealers")
public class DealerController {

    private final DealerService dealerService;

    public DealerController(DealerService dealerService) {
        this.dealerService = dealerService;
    }

    @GetMapping
    public List<Dealer> getAll() {
        return dealerService.getAll();
    }

    @GetMapping("/{id}")
    public Dealer getById(@PathVariable Long id) {
        return dealerService.getById(id);
    }

    @PostMapping
    public ResponseEntity<Dealer> create(@RequestBody Dealer dealer) {
        return ResponseEntity.status(HttpStatus.CREATED).body(dealerService.create(dealer));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        dealerService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
