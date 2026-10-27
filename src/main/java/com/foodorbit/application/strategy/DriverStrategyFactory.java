
package com.foodorbit.application.strategy;

import com.foodorbit.domain.order.OrderType;

public class DriverStrategyFactory {

    public DriverSelectionStrategy getStrategy(
            OrderType orderType,
            boolean containsIceCream) {

        if (orderType == null) {
            throw new IllegalArgumentException(
                    "Order type cannot be null");
        }

        if (orderType == OrderType.EXPRESS || containsIceCream) {
            return new FastestDriverStrategy();
        }

        return new NearestDriverStrategy();
    }
}
