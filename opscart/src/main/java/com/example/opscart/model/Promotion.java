package com.example.opscart.model;

import java.math.BigDecimal;

public class Promotion {

    private final BigDecimal discountRate;

    public Promotion(BigDecimal discountRate) {
        this.discountRate = discountRate;
    }

    public BigDecimal getDiscountRate() {
        return discountRate;
    }
}
