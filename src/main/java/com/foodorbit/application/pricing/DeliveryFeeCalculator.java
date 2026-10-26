package com.foodorbit.application.pricing;

public class DeliveryFeeCalculator {

    public double calculateDeliveryFee(double distanceKm, double ratePerKm) {

        if (distanceKm < 0) {
            throw new IllegalArgumentException("Distance cannot be negative");
        }

        if (ratePerKm < 0) {
            throw new IllegalArgumentException("Rate cannot be negative");
        }

        return distanceKm * ratePerKm;
    }
}