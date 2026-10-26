package com.foodorbit.application.pricing;

public class ExpressPricingStrategy implements PricingStrategy {

    private final double expressFee;

    public ExpressPricingStrategy(double expressFee) {

        if (expressFee < 0) {
            throw new IllegalArgumentException(
                "Express fee cannot be negative"
            );
        }

        this.expressFee = expressFee;
    }

    @Override
    public double calculatePrice(double basePrice) {

        if (basePrice < 0) {
            throw new IllegalArgumentException(
                "Base price cannot be negative"
            );
        }

        return basePrice + expressFee;
    }
}
