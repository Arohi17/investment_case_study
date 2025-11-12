package com.personalfinance.prp.service;

import com.personalfinance.prp.model.Investment;
import com.personalfinance.prp.repository.InvestmentRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class InvestmentService {

    private final InvestmentRepository repository;

    public InvestmentService(InvestmentRepository repository) {
        this.repository = repository;
    }

    public Investment addInvestment(Investment investment, String userId) {
        investment.setUserId(userId);
        return repository.save(investment);
    }

    public List<Investment> getAllInvestments(String userId) {
        return repository.findByUserId(userId);
    }


    public Investment getInvestmentByKey(String key, String userId) {
        Investment investment = repository.findByKey(key, userId);
        if (investment == null) {
            throw new RuntimeException("Investment not found or access denied");
        }
        return investment;
    }

    public Investment updateInvestment(String key, Investment updated, String userId) {
        Investment existing = repository.findByKey(key, userId);
        if (existing == null) {
            throw new RuntimeException("Investment not found or access denied");
        }
        updated.setUserId(userId);
        return repository.update(key, updated, userId);
    }

    public void deleteInvestment(String key, String userId) {
        Investment existing = repository.findByKey(key, userId);
        if (existing == null) {
            throw new RuntimeException("Investment not found or access denied");
        }
        repository.deleteByKey(key, userId);
    }

    public List<Map<String,Object>> getPerformance(String userId) {
        List<Investment> investments = repository.findByUserId(userId);
        List<Map<String, Object>> performancesList = new ArrayList<>();

       for (Investment investment : investments) {
           Map<String, Object> data = new HashMap<>();
           data.put("name", investment.getKey());
           data.put("investmentValue", investment.getInvestmentValue());
           data.put("currentValue", investment.getCurrentValue());

           if (investment.getInvestmentValue() != null && investment.getCurrentValue() != null) {
               double gain = investment.getCurrentValue() - investment.getInvestmentValue();
               double percentage = (gain / investment.getInvestmentValue()) * 100;
               data.put("gainLossAmount", percentage);
               data.put("gainLossPercentage", percentage);
           } else {
               data.put("gainLossAmount", null);
               data.put("gainLossPercentage", null);
           }
           performancesList.add(data);
       }
           return performancesList;
       }

    }


