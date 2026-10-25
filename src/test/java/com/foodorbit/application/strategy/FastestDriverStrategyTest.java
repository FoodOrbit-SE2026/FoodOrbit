package com.foodorbit.application.strategy;

import static org.junit.jupiter.api.Assertions.*;
import com.foodorbit.domain.driver.MotorcycleDriver;
import org.junit.jupiter.api.Test;
import com.foodorbit.domain.driver.CarDriver; 
import java.util.List;
import com.foodorbit.domain.driver.Driver;
class FastestDriverStrategyTest {

	@Test
	void testSelectFastestDriver() { 
		CarDriver driver1 = new CarDriver(
			    1, "Driver One", "0590000001", 1.1, 0);
		MotorcycleDriver driver2 = new MotorcycleDriver(
			    2, "Driver Two", "0590000002", 1, 0);
		FastestDriverStrategy strategy = new FastestDriverStrategy();
		Driver selectedDriver = strategy.selectDriver(
			    List.of(driver1, driver2), 0, 0);
		assertSame(driver1, selectedDriver);
	}
	@Test
	void testBusyDriverIsNotSelected() {

	}
}
