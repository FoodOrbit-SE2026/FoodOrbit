
package com.foodorbit.presentation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import com.foodorbit.application.payment.CashPaymentService;
import com.foodorbit.application.strategy.DriverSelectionStrategy;
import com.foodorbit.application.strategy.FastestDriverStrategy;
import com.foodorbit.application.strategy.NearestDriverStrategy;
import com.foodorbit.domain.driver.Driver;
import com.foodorbit.domain.driver.DriverStatus;
import com.foodorbit.domain.driver.MotorcycleDriver;
import com.foodorbit.domain.driver.ElectricVehicleDriver;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public final class AppStore {

    private static final AppStore INSTANCE = new AppStore();

    private final AtomicInteger nextOrderId =
            new AtomicInteger(1001);

    private final ObservableList<CustomerOrder> orders =
            FXCollections.observableArrayList();

    private final ObservableList<Driver> drivers =
            FXCollections.observableArrayList();

    private final ObservableList<PaymentRecord> payments =
            FXCollections.observableArrayList();

    private final ObservableList<NotificationRecord> notifications =
            FXCollections.observableArrayList();

    private final CashPaymentService cashPaymentService =
            new CashPaymentService();

    private int nextNotificationId = 1;

    private AppStore() {
        loadDemoDrivers();
    }

    public static AppStore get() {
        return INSTANCE;
    }

    public ObservableList<CustomerOrder> orders() {
        return orders;
    }

    public ObservableList<Driver> drivers() {
        return drivers;
    }

    public ObservableList<PaymentRecord> payments() {
        return payments;
    }

    public ObservableList<NotificationRecord> notifications() {
        return notifications;
    }

    // ---------------------------------------
    // DEMO DRIVERS
    // ---------------------------------------

    private void loadDemoDrivers() {

        addDriver(new MotorcycleDriver(
                101, "Ahmad", "0599123456", 1, 1));

        addDriver(new ElectricVehicleDriver(
                102, "Omar", "0599123457", 4, 0, 100));

        addDriver(new MotorcycleDriver(
                103, "Khaled", "0599123458", 8, 8));

        Driver yousef = new ElectricVehicleDriver(
                104, "Yousef", "0599123459", 2, 2, 90);

        yousef.updateStatus(DriverStatus.BUSY);
        addDriver(yousef);

        Driver ali = new MotorcycleDriver(
                105, "Ali", "0599123460", 3, 3);

        ali.updateStatus(DriverStatus.OFFLINE);
        addDriver(ali);

        addDriver(new ElectricVehicleDriver(
                106, "Sara", "0599123461", 6, 1, 15));

        addDriver(new ElectricVehicleDriver(
                107, "Lina", "0599123462", 0, 2, 80));
    }

    // ---------------------------------------
    // DRIVER MANAGEMENT
    // ---------------------------------------

    public void addDriver(Driver driver) {

        if (driver == null) {
            throw new IllegalArgumentException(
                    "Driver is required");
        }

        boolean duplicate = drivers.stream()
                .anyMatch(d ->
                        d.getDriverId() == driver.getDriverId());

        if (duplicate) {
            throw new IllegalArgumentException(
                    "Driver ID already exists");
        }

        drivers.add(driver);
    }

    public void removeDriver(Driver driver) {

        if (driver == null) {
            return;
        }

        boolean assigned = orders.stream()
                .anyMatch(order ->
                        order.assignedDriver == driver
                        && !order.status.equals("Delivered")
                        && !order.status.equals("Cancelled"));

        if (assigned) {
            throw new IllegalStateException(
                    "Driver has an active delivery");
        }

        drivers.remove(driver);
    }

    // ---------------------------------------
    // ORDER CREATION
    // ---------------------------------------

    public CustomerOrder placeOrder(
            String customer,
            String phone,
            String address,
            String restaurant,
            String paymentMethod,
            List<String> items,
            double total) {

        if (customer == null || customer.isBlank()
                || phone == null || phone.isBlank()
                || address == null || address.isBlank()
                || restaurant == null || restaurant.isBlank()
                || items == null || items.isEmpty()
                || !Double.isFinite(total)
                || total < 0) {

            throw new IllegalArgumentException(
                    "Invalid order details");
        }

        CustomerOrder order = new CustomerOrder(
                "FO-" + nextOrderId.getAndIncrement(),
                customer.trim(),
                phone.trim(),
                address.trim(),
                restaurant,
                paymentMethod,
                items,
                total
        );

        orders.add(order);

        PaymentRecord payment = new PaymentRecord(
                "PAY-" + order.id,
                order.id,
                order.customer,
                order.paymentMethod,
                order.total
        );

        payments.add(payment);

        notifyOrder(order,
                "New order placed at " + order.restaurant);

        return order;
    }

    // ---------------------------------------
    // DRIVER ASSIGNMENT
    // ---------------------------------------

    public Driver assignDriver(
            CustomerOrder order,
            String strategyName,
            double pickupX,
            double pickupY,
            double distanceKm,
            double orderWeightKg) {

        if (order == null || !orders.contains(order)) {
            throw new IllegalArgumentException(
                    "Select a valid order");
        }

        if (!order.status.equals("Confirmed")) {
            throw new IllegalStateException(
                    "Only confirmed orders can be assigned");
        }

        if (order.assignedDriver != null) {
            throw new IllegalStateException(
                    "This order already has a driver");
        }

        if (!Double.isFinite(pickupX)
                || !Double.isFinite(pickupY)
                || !Double.isFinite(distanceKm)
                || !Double.isFinite(orderWeightKg)
                || distanceKm < 0
                || orderWeightKg <= 0) {

            throw new IllegalArgumentException(
                    "Invalid location, distance or weight");
        }

        List<Driver> eligibleDrivers = new ArrayList<>();

        for (Driver driver : drivers) {

            if (driver.isAvailable()
                    && driver.canDeliver(
                            distanceKm, orderWeightKg)) {

                eligibleDrivers.add(driver);
            }
        }

        if (eligibleDrivers.isEmpty()) {
            throw new IllegalStateException(
                    "No eligible available drivers");
        }

        DriverSelectionStrategy strategy;

        if ("Nearest".equals(strategyName)) {
            strategy = new NearestDriverStrategy();

        } else if ("Fastest".equals(strategyName)) {
            strategy = new FastestDriverStrategy();

        } else {
            throw new IllegalArgumentException(
                    "Unknown selection strategy");
        }

        Driver selected = strategy.selectDriver(
                eligibleDrivers,
                pickupX,
                pickupY
        );

        if (selected == null) {
            throw new IllegalStateException(
                    "No driver could be selected");
        }

        selected.updateStatus(DriverStatus.BUSY);

        order.assignedDriver = selected;
        order.selectionStrategy = strategyName;

        notifyOrder(order,
                "Driver assigned: " + selected.getName()
                + " (" + strategyName + ")");

        orders.set(orders.indexOf(order), order);

        return selected;
    }

    // ---------------------------------------
    // ORDER STATUS
    // ---------------------------------------

    public void changeOrderStatus(
            CustomerOrder order,
            String newStatus) {

        if (order == null || !orders.contains(order)) {
            throw new IllegalArgumentException(
                    "Invalid order");
        }

        if (order.status.equals("Delivered")
                || order.status.equals("Cancelled")) {

            throw new IllegalStateException(
                    "Order is already finished");
        }

        boolean allowed = switch (newStatus) {

            case "Confirmed" ->
                    order.status.equals("Pending");

            case "Preparing" ->
                    order.status.equals("Confirmed");

            case "Out for Delivery" ->
                    order.status.equals("Preparing")
                    && order.assignedDriver != null;

            case "Delivered" ->
                    order.status.equals("Out for Delivery");

            case "Cancelled" -> true;

            default -> false;
        };

        if (!allowed) {
            throw new IllegalStateException(
                    "Invalid order status transition");
        }

        order.status = newStatus;

        notifyOrder(order,
                "Order status updated to " + newStatus);

        if (newStatus.equals("Delivered")
                && order.assignedDriver != null) {

            order.assignedDriver.completeDelivery();

            order.assignedDriver.updateStatus(
                    DriverStatus.AVAILABLE);
        }

        if (newStatus.equals("Cancelled")
                && order.assignedDriver != null) {

            order.assignedDriver.updateStatus(
                    DriverStatus.AVAILABLE);
        }

        orders.set(orders.indexOf(order), order);
    }

    // ---------------------------------------
    // PAYMENTS
    // ---------------------------------------

    public void collectCash(
            CustomerOrder order,
            double received) {

        if (order == null || !orders.contains(order)) {
            throw new IllegalArgumentException(
                    "Select an order");
        }

        PaymentRecord payment = payments.stream()
                .filter(p -> p.orderId.equals(order.id))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Payment not found"));

        if (payment.status.equals("Refunded")) {
            throw new IllegalStateException(
                    "Payment has been refunded");
        }

        if (payment.status.equals("Completed")) {
            throw new IllegalStateException(
                    "Payment already completed");
        }

        if (order.getStatus().equals("Cancelled")) {
            throw new IllegalStateException(
                    "Cancelled order cannot be paid");
        }

        if (!cashPaymentService.processPayment(
                payment.amount, received)) {

            throw new IllegalArgumentException(
                    "Cash received is insufficient");
        }

        payment.status = "Completed";

        payments.set(
                payments.indexOf(payment), payment);

        notifyOrder(order,
                "Cash payment collected: ₪"
                + String.format("%.2f", payment.amount));
    }

    public void refundPayment(PaymentRecord payment) {

        if (payment == null
                || !payments.contains(payment)) {

            throw new IllegalArgumentException(
                    "Select a payment");
        }

        if (!payment.status.equals("Completed")) {
            throw new IllegalStateException(
                    "Only completed payments can be refunded");
        }

        payment.status = "Refunded";

        payments.set(
                payments.indexOf(payment), payment);

        orders.stream()
                .filter(order ->
                        order.id.equals(payment.orderId))
                .findFirst()
                .ifPresent(order ->
                        notifyOrder(order, "Payment refunded"));
    }

    // ---------------------------------------
    // NOTIFICATIONS
    // ---------------------------------------

    private void notifyOrder(
            CustomerOrder order,
            String message) {

        NotificationRecord notification =
                new NotificationRecord(
                        "N-" + nextNotificationId++,
                        order.id,
                        order.customer,
                        message
                );

        notifications.add(0, notification);
    }

    // ---------------------------------------
    // CUSTOMER ORDER MODEL
    // ---------------------------------------

    public static final class CustomerOrder {

        public final String id;
        public final String customer;
        public final String phone;
        public final String address;
        public final String restaurant;
        public final String paymentMethod;
        public final List<String> items;
        public final double total;

        private String status = "Pending";
        private Driver assignedDriver;
        private String selectionStrategy;

        private CustomerOrder(
                String id,
                String customer,
                String phone,
                String address,
                String restaurant,
                String paymentMethod,
                List<String> items,
                double total) {

            this.id = id;
            this.customer = customer;
            this.phone = phone;
            this.address = address;
            this.restaurant = restaurant;
            this.paymentMethod = paymentMethod;

            this.items = Collections.unmodifiableList(
                    new ArrayList<>(items));

            this.total = total;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {

            if (status == null || status.isBlank()) {
                throw new IllegalArgumentException(
                        "Status required");
            }

            this.status = status;
        }

        public Driver getAssignedDriver() {
            return assignedDriver;
        }

        public String getDriverName() {

            return assignedDriver == null
                    ? "Not Assigned"
                    : assignedDriver.getName();
        }

        public String getSelectionStrategy() {

            return selectionStrategy == null
                    ? "-"
                    : selectionStrategy;
        }
    }

    // ---------------------------------------
    // PAYMENT MODEL
    // ---------------------------------------

    public static final class PaymentRecord {

        public final String id;
        public final String orderId;
        public final String customer;
        public final String method;
        public final double amount;

        private String status = "Pending";

        private PaymentRecord(
                String id,
                String orderId,
                String customer,
                String method,
                double amount) {

            this.id = id;
            this.orderId = orderId;
            this.customer = customer;
            this.method = method;
            this.amount = amount;
        }

        public String getStatus() {
            return status;
        }
    }

    // ---------------------------------------
    // NOTIFICATION MODEL
    // ---------------------------------------

    public static final class NotificationRecord {

        public final String id;
        public final String orderId;
        public final String recipient;
        public final String message;

        private boolean read;

        private NotificationRecord(
                String id,
                String orderId,
                String recipient,
                String message) {

            this.id = id;
            this.orderId = orderId;
            this.recipient = recipient;
            this.message = message;
        }

        public String getStatus() {
            return read ? "Read" : "Unread";
        }

        public void setRead(boolean value) {
            read = value;
        }
    }
}
