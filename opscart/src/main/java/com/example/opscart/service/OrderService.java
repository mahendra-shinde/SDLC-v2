package com.example.opscart.service;

import com.example.opscart.model.Order;
import com.example.opscart.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class OrderService {

    private final PromotionService promotionService;
    private final OrderRepository orderRepository;

    public OrderService(PromotionService promotionService, OrderRepository orderRepository) {
        this.promotionService = promotionService;
        this.orderRepository = orderRepository;
    }

    public BigDecimal calculateFinalPrice(BigDecimal total, String promoCode) {
        if (total == null) {
            throw new IllegalArgumentException("total must not be null");
        }

        BigDecimal discountRate = promotionService
                .getActivePromotion(promoCode)
                .map(promo -> promo.getDiscountRate())
                .orElse(BigDecimal.ZERO);

        return total.subtract(total.multiply(discountRate));
    }

    public Order checkout(BigDecimal total, String promoCode) {
        BigDecimal finalPrice = calculateFinalPrice(total, promoCode);

        Order order = new Order();
        order.setTotal(total);
        order.setFinalPrice(finalPrice);
        order.setPromoCode(promoCode);
        order.setStatus("PLACED");
        return orderRepository.save(order);
    }

    public Order getById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + id));
    }
}
