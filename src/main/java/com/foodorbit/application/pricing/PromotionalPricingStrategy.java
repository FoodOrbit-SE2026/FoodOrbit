package com.foodorbit.application.pricing;

public class PromotionalPricingStrategy implements PricingStrategy {

    private final double discountPercentage;

    public PromotionalPricingStrategy(double discountPercentage) {

        if (discountPercentage < 0 || discountPercentage > 100) {
            throw new IllegalArgumentException(
                "Discount percentage must be between 0 and 100"
            );
        }

        this.discountPercentage = discountPercentage;
    }

    @Override
    public double calculatePrice(double basePrice) {

        if (basePrice < 0) {
            throw new IllegalArgumentException(
                "Base price cannot be negative"
            );
        }

        return basePrice * (1 - discountPercentage / 100);
    }
}
