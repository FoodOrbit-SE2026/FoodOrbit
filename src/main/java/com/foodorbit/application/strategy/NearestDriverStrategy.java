package com.foodorbit.application.strategy;

import java.util.List;

import com.foodorbit.domain.driver.Driver;

public class NearestDriverStrategy implements DriverSelectionStrategy {

	@Override
	public Driver selectDriver(List<Driver> eligibleDrivers, double pickupX, double pickupY) {
		
		if (eligibleDrivers == null || eligibleDrivers.isEmpty()) {
		    return null;
		}

		Driver nearestDriver = null;
		double shortestDistance = Double.MAX_VALUE;
		for (Driver driver : eligibleDrivers) {

		    double dx = driver.getCurrentX() - pickupX;
		    double dy = driver.getCurrentY() - pickupY;

		    double distance = Math.sqrt(dx * dx + dy * dy);

		    if (distance < shortestDistance) {
		        shortestDistance = distance;
		        nearestDriver = driver;
		    }
		}

		return nearestDriver;
	}

}
