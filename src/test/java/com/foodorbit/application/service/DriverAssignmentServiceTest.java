package com.foodorbit.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.foodorbit.application.strategy.NearestDriverStrategy;
import com.foodorbit.domain.driver.BicycleDriver;
import com.foodorbit.domain.driver.CarDriver;
import com.foodorbit.domain.driver.Driver;
import com.foodorbit.domain.driver.DriverStatus;
import com.foodorbit.domain.driver.ElectricVehicleDriver;
class DriverAssignmentServiceTest {

	@Test
	void testAssignDriver() {
		DriverAssignmentService service =
		        new DriverAssignmentService(new NearestDriverStrategy());
		Driver result = service.assignDriver(
		        Collections.emptyList(), 0, 0, 5, 2);

		assertNull(result);
	}
	@Test
	void testSelectNearestAvailableDriver() {
		CarDriver driver1 = new CarDriver(
		        1, "Driver One", "0590000001", 1, 1);
		CarDriver driver2 = new CarDriver(
		        2, "Driver Two", "0590000002", 5, 5);
		DriverAssignmentService service =
		        new DriverAssignmentService(new NearestDriverStrategy());

		Driver selectedDriver = service.assignDriver(
		        List.of(driver1, driver2), 0, 0, 5, 2);
		assertSame(driver1, selectedDriver);
		assertEquals(DriverStatus.BUSY, selectedDriver.getStatus());
	}
	@Test
	void testBusyDriverIsNotSelected() {
		CarDriver busyDriver = new CarDriver(
			    1, "Busy Driver", "0590000001", 1, 1);

			busyDriver.updateStatus(DriverStatus.BUSY);
			CarDriver availableDriver = new CarDriver(
				    2, "Available Driver", "0590000002", 5, 5);
			DriverAssignmentService service =
				    new DriverAssignmentService(new NearestDriverStrategy());
			Driver selectedDriver = service.assignDriver(
				    List.of(busyDriver, availableDriver), 0, 0, 5, 2);
			assertSame(availableDriver, selectedDriver);
			
	}
	@Test
	void testDriverCannotExceedMaximumDistance() {
		BicycleDriver driver = new BicycleDriver(
			    3, "Bicycle Driver", "0590000003", 1, 1);
		DriverAssignmentService service =
			    new DriverAssignmentService(new NearestDriverStrategy());
		Driver selectedDriver = service.assignDriver(
			    List.of(driver), 0, 0, 1000, 2);
		assertNull(selectedDriver);
	}
	@Test
	void testDriverCannotExceedMaximumWeight() {
		BicycleDriver driver = new BicycleDriver(
			    4, "Bicycle Driver", "0590000004", 1, 1);
		DriverAssignmentService service =
			    new DriverAssignmentService(new NearestDriverStrategy());
		Driver selectedDriver = service.assignDriver(
			    List.of(driver), 0, 0, 5, 1000);
		assertNull(selectedDriver);
	}
	@Test
	void testElectricVehicleBatteryRange() {
		ElectricVehicleDriver driver = new ElectricVehicleDriver(
			    5, "Electric Driver", "0590000005", 1, 1, 50);
		DriverAssignmentService service =
			    new DriverAssignmentService(new NearestDriverStrategy());
		Driver selectedDriver = service.assignDriver(
			    List.of(driver), 0, 0, 120, 5);
		assertNull(selectedDriver);
	}
	@Test
	void testElectricVehicleWithEnoughBattery() {
		ElectricVehicleDriver driver = new ElectricVehicleDriver(
			    6, "Electric Driver", "0590000006", 1, 1, 80);
		DriverAssignmentService service =
			    new DriverAssignmentService(new NearestDriverStrategy());
		Driver selectedDriver = service.assignDriver(
			    List.of(driver), 0, 0, 120, 5);
		assertSame(driver, selectedDriver);
	}
	@Test
	void testNoEligibleDrivers() {
		BicycleDriver driver = new BicycleDriver(
			    7, "Bicycle Driver", "0590000007", 1, 1);
		DriverAssignmentService service =
			    new DriverAssignmentService(new NearestDriverStrategy());
		Driver selectedDriver = service.assignDriver(
			    List.of(driver), 0, 0, 20, 2);
		assertNull(selectedDriver);
	}
	@Test
	void testDriverBecomesBusyAfterAssignment() {
		CarDriver driver = new CarDriver(
			    8, "Car Driver", "0590000008", 1, 1);
		DriverAssignmentService service =
			    new DriverAssignmentService(new NearestDriverStrategy());
		Driver selectedDriver = service.assignDriver(
			    List.of(driver), 0, 0, 5, 2);
		assertEquals(DriverStatus.BUSY, driver.getStatus());
	}
	@Test
	void testDriverCannotReceiveTwoOrders() {
		CarDriver driver = new CarDriver(
			    9, "Car Driver", "0590000009", 1, 1);
		DriverAssignmentService service =
			    new DriverAssignmentService(new NearestDriverStrategy());
		Driver firstOrderDriver = service.assignDriver(
			    List.of(driver), 0, 0, 5, 2);
		Driver secondOrderDriver = service.assignDriver(
			    List.of(driver), 0, 0, 5, 2);
		assertNull(secondOrderDriver);
		assertSame(driver, firstOrderDriver);
	}
	@Test
	void testRejectsNullStrategy() {
		assertThrows(IllegalArgumentException.class, () -> {
		    new DriverAssignmentService(null);
		});
	}
	@Test
	void testAssignDriverWithNullList() {
		DriverAssignmentService service =
			    new DriverAssignmentService(new NearestDriverStrategy());
		Driver result = service.assignDriver(null, 0, 0, 5, 2);
		assertNull(result);
	}
	@Test
	void testAssignDriverWithNullElement() {
		DriverAssignmentService service =
			    new DriverAssignmentService(new NearestDriverStrategy());
		List<Driver> drivers = new ArrayList<>();
		drivers.add(null);
		Driver result = service.assignDriver(drivers, 0, 0, 5, 2);
		assertNull(result);
	}
}
