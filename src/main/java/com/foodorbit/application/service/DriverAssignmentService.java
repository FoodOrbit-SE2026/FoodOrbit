package com.foodorbit.application.service;
import java.util.List;
import java.util.ArrayList;

import com.foodorbit.domain.driver.Driver;
import com.foodorbit.domain.driver.DriverStatus;
import com.foodorbit.application.strategy.DriverSelectionStrategy;
public class DriverAssignmentService {
	private final DriverSelectionStrategy strategy;

	public DriverAssignmentService(DriverSelectionStrategy strategy) {
	    if (strategy == null) {
	        throw new IllegalArgumentException("Strategy cannot be null");
	    }

	    this.strategy = strategy;
	}
	public Driver assignDriver(List<Driver> drivers,
            double pickupX,
            double pickupY,
            double deliveryDistanceKm,
            double orderWeightKg) {
		if (drivers == null || drivers.isEmpty()) {
		    return null;
		}

		List<Driver> eligibleDrivers = new ArrayList<>();
		for (Driver driver : drivers) {
		    if (driver != null
		            && driver.isAvailable()
		            && driver.canDeliver(deliveryDistanceKm, orderWeightKg)) {

		        eligibleDrivers.add(driver);
		    }
		}
		    Driver selectedDriver = strategy.selectDriver(
		            eligibleDrivers, pickupX, pickupY);

		    if (selectedDriver != null) {
		        selectedDriver.updateStatus(DriverStatus.BUSY);
		    }

		    return selectedDriver;
		}
}
	

