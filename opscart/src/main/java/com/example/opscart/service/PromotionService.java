package com.example.opscart.service;

import com.example.opscart.model.Promotion;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class PromotionService {

    public Optional<Promotion> getActivePromotion(String code) {
        if ("SAVE10".equalsIgnoreCase(code)) {
            return Optional.of(new Promotion(new BigDecimal("0.10")));
        }
        if ("SAVE20".equalsIgnoreCase(code)) {
            return Optional.of(new Promotion(new BigDecimal("0.20")));
        }
        return Optional.empty();
    }
}
