package com.personalfinance.prp.controller;

import com.personalfinance.prp.model.Investment;
import com.personalfinance.prp.service.InvestmentService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/investments")
public class InvestmentController {

    private final InvestmentService service;

    public InvestmentController(InvestmentService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Investment> addInvestment(@RequestBody Investment investment,
                                                    HttpServletRequest request) {
        String userId = (String) request.getAttribute("userId");
        Investment saved = service.addInvestment(investment, userId);
        return ResponseEntity.status(201).body(saved);
    }

    @GetMapping
    public ResponseEntity<List<Investment>> getAllInvestments(HttpServletRequest request) {
        String userId = (String) request.getAttribute("userId");
        List<Investment> investments = service.getAllInvestments(userId);
        return ResponseEntity.ok(investments);
    }

    @GetMapping("/{key}")
    public ResponseEntity<Investment> getInvestmentByKey(@PathVariable String key,
                                                         HttpServletRequest request) {
        String userId = (String) request.getAttribute("userId");
        Investment investment = service.getInvestmentByKey(key, userId);
        return ResponseEntity.ok(investment);
    }

    @PutMapping("/{key}")
    public ResponseEntity<Investment> updateInvestment(@PathVariable String key,
                                                       @RequestBody Investment updatedInvestment,
                                                       HttpServletRequest request) {
        String userId = (String) request.getAttribute("userId");
        Investment investment = service.updateInvestment(key, updatedInvestment, userId);
        return ResponseEntity.ok(investment);
    }

    @DeleteMapping("/{key}")
    public ResponseEntity<Void> deleteInvestment(@PathVariable String key,
                                                 HttpServletRequest request) {
        String userId = (String) request.getAttribute("userId");
        service.deleteInvestment(key, userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/performance")
    public ResponseEntity<List<Map<String, Object>>> getInvestmentPerformance(HttpServletRequest request) {
        String userId = (String) request.getAttribute("userId");
        List<Map<String, Object>> performances = service.getPerformance(userId);
        return ResponseEntity.ok(performances);
    }
}