package com.foodorbit.application.pricing;

public class NormalPricingStrategy implements PricingStrategy {

    @Override
    public double calculatePrice(double basePrice) {

        if (basePrice < 0) {
            throw new IllegalArgumentException("Base price cannot be negative");
        }

        return basePrice;
    }
}