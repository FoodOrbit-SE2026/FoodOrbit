package com.foodorbit.application.strategy;

import java.util.List;

import com.foodorbit.domain.driver.Driver;

public class FastestDriverStrategy implements DriverSelectionStrategy {

	@Override
	public Driver selectDriver(List<Driver> eligibleDrivers, double pickupX, double pickupY) {
		// TODO Auto-generated method stub
		if (eligibleDrivers == null || eligibleDrivers.isEmpty()) {
		    return null;
		}

		Driver fastestDriver = null;
		double shortestTime = Double.MAX_VALUE;
		for (Driver driver : eligibleDrivers) {

		    double speed = driver.getAverageSpeedKmH();

		    if (speed <= 0 || !Double.isFinite(speed)) {
		        continue;
		    }

		    double dx = driver.getCurrentX() - pickupX;
		    double dy = driver.getCurrentY() - pickupY;

		    double distance = Math.sqrt(dx * dx + dy * dy);

		    double time = distance / speed;

		    if (time < shortestTime) {
		        shortestTime = time;
		        fastestDriver = driver;
		    }
		}

		return fastestDriver;
	}

}
