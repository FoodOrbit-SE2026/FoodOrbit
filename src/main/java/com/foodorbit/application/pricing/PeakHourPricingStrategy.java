package com.foodorbit.application.pricing;

public class PeakHourPricingStrategy implements PricingStrategy {

    private final double peakMultiplier;

    public PeakHourPricingStrategy(double peakMultiplier) {
        if (peakMultiplier < 1.0) {
            throw new IllegalArgumentException(
                "Peak multiplier must be at least 1.0"
            );
        }

        this.peakMultiplier = peakMultiplier;
    }

    @Override
    public double calculatePrice(double basePrice) {

        if (basePrice < 0) {
            throw new IllegalArgumentException(
                "Base price cannot be negative"
            );
        }

        return basePrice * peakMultiplier;
    }
}
