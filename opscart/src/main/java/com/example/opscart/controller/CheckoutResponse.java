package com.example.opscart.controller;

import java.math.BigDecimal;

public record CheckoutResponse(Long orderId, BigDecimal total, BigDecimal finalPrice, String status) {
}
