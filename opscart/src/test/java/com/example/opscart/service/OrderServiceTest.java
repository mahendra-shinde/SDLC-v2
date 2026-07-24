package com.example.opscart.service;

import com.example.opscart.model.Promotion;
import com.example.opscart.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private PromotionService promotionService;

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private OrderService orderService;

    @Test
    void calculateFinalPrice_withSave10Discount_returnsDiscountedValue() {
        when(promotionService.getActivePromotion("SAVE10"))
                .thenReturn(Optional.of(new Promotion(new BigDecimal("0.10"))));

        BigDecimal result = orderService.calculateFinalPrice(new BigDecimal("100.00"), "SAVE10");

        assertThat(result).isEqualByComparingTo("90.00");
    }

    @Test
    void calculateFinalPrice_whenPromoMissing_returnsOriginalTotal() {
        when(promotionService.getActivePromotion("NA")).thenReturn(Optional.empty());

        BigDecimal result = orderService.calculateFinalPrice(new BigDecimal("100.00"), "NA");

        assertThat(result).isEqualByComparingTo("100.00");
    }

    @Test
    void calculateFinalPrice_whenTotalNull_throwsIllegalArgumentException() {
        assertThatThrownBy(() -> orderService.calculateFinalPrice(null, "SAVE10"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("total must not be null");
    }
}
