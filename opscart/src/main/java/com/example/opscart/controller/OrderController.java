package com.example.opscart.controller;

import com.example.opscart.model.Order;
import com.example.opscart.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/checkout")
    @ResponseStatus(HttpStatus.CREATED)
    public CheckoutResponse checkout(
            @RequestBody @Valid CheckoutRequest request,
            @RequestParam(required = false) String promoCode) {
        Order order = orderService.checkout(request.getTotal(), promoCode);
        return new CheckoutResponse(order.getId(), order.getTotal(), order.getFinalPrice(), order.getStatus());
    }

    @GetMapping("/{id}")
    public CheckoutResponse getById(@PathVariable Long id) {
        Order order = orderService.getById(id);
        return new CheckoutResponse(order.getId(), order.getTotal(), order.getFinalPrice(), order.getStatus());
    }
}
