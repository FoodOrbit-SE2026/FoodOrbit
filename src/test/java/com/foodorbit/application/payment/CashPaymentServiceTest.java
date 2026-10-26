package com.foodorbit.application.payment;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class CashPaymentServiceTest {

    private final CashPaymentService paymentService =
            new CashPaymentService();

    @Test
    void paymentWithExactAmount() {
        assertTrue(paymentService.processPayment(50, 50));
    }

    @Test
    void paymentWithExtraAmount() {
        assertTrue(paymentService.processPayment(50, 60));
    }

    @Test
    void paymentWithInsufficientAmount() {
        assertFalse(paymentService.processPayment(50, 30));
    }

    @Test
    void paymentWithNegativePaidAmount() {
        assertThrows(IllegalArgumentException.class,
                () -> paymentService.processPayment(50, -5));
    }

    @Test
    void paymentWithZeroTotalAmount() {
        assertThrows(IllegalArgumentException.class,
                () -> paymentService.processPayment(0, 20));
    }

    @Test
    void paymentWithNegativeTotalAmount() {
        assertThrows(IllegalArgumentException.class,
                () -> paymentService.processPayment(-10, 20));
    }
}
