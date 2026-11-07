
package com.foodorbit.presentation;

import com.foodorbit.domain.driver.Driver;

import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class OrdersPage extends VBox {

    private final TableView<AppStore.CustomerOrder> table =
            new TableView<>();

    public OrdersPage() {

        setSpacing(18);
        setPadding(new Insets(15));

        Label title = new Label("Orders Management");
        title.getStyleClass().add("page-title");

        Label subtitle = new Label(
                "Manage orders, assign drivers and track deliveries");
        subtitle.getStyleClass().add("page-subtitle");

        TableColumn<AppStore.CustomerOrder, String> idCol =
                column("Order ID", order -> order.id);

        TableColumn<AppStore.CustomerOrder, String> customerCol =
                column("Customer", order -> order.customer);

        TableColumn<AppStore.CustomerOrder, String> restaurantCol =
                column("Restaurant", order -> order.restaurant);

        TableColumn<AppStore.CustomerOrder, String> totalCol =
                column("Total",
                        order -> String.format("₪%.2f", order.total));

        TableColumn<AppStore.CustomerOrder, String> statusCol =
                column("Status",
                        AppStore.CustomerOrder::getStatus);

        TableColumn<AppStore.CustomerOrder, String> driverCol =
                column("Assigned Driver",
                        AppStore.CustomerOrder::getDriverName);

        TableColumn<AppStore.CustomerOrder, String> strategyCol =
                column("Strategy",
                        AppStore.CustomerOrder::getSelectionStrategy);

        table.getColumns().addAll(
                idCol,
                customerCol,
                restaurantCol,
                totalCol,
                statusCol,
                driverCol,
                strategyCol
        );

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY);

        table.setItems(AppStore.get().orders());

        table.setPlaceholder(
                new Label("No orders yet. Place an order from Restaurants."));

        table.setPrefHeight(400);
        VBox.setVgrow(table, Priority.ALWAYS);

        Button assignButton = new Button("Assign Driver");

        assignButton.setStyle(
                "-fx-background-color: #176b50;" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 10 16;" +
                "-fx-background-radius: 9;");

        assignButton.setOnAction(e -> assignDriver());

        Button confirmedButton = new Button("Confirmed");
        Button preparingButton = new Button("Preparing");
        Button outButton = new Button("Out for Delivery");
        Button deliveredButton = new Button("Delivered");
        Button cancelledButton = new Button("Cancelled");
        Button detailsButton = new Button("View Details");

        confirmedButton.setOnAction(
                e -> changeStatus("Confirmed"));

        preparingButton.setOnAction(
                e -> changeStatus("Preparing"));

        outButton.setOnAction(
                e -> changeStatus("Out for Delivery"));

        deliveredButton.setOnAction(
                e -> changeStatus("Delivered"));

        cancelledButton.setOnAction(
                e -> changeStatus("Cancelled"));

        detailsButton.setOnAction(e -> viewDetails());

        HBox actions = new HBox(
                9,
                assignButton,
                confirmedButton,
                preparingButton,
                outButton,
                deliveredButton,
                cancelledButton,
                detailsButton
        );

        actions.setAlignment(Pos.CENTER_LEFT);

        javafx.scene.control.ScrollPane actionScroll =
                new javafx.scene.control.ScrollPane(actions);

        actionScroll.setFitToHeight(true);
        actionScroll.setHbarPolicy(
                javafx.scene.control.ScrollPane.ScrollBarPolicy.AS_NEEDED);

        actionScroll.setVbarPolicy(
                javafx.scene.control.ScrollPane.ScrollBarPolicy.NEVER);

        actionScroll.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-background: transparent;");

        getChildren().addAll(
                title,
                subtitle,
                table,
                actionScroll
        );
    }

    private TableColumn<AppStore.CustomerOrder, String> column(
            String title,
            java.util.function.Function<AppStore.CustomerOrder, String> getter) {

        TableColumn<AppStore.CustomerOrder, String> column =
                new TableColumn<>(title);

        column.setCellValueFactory(data ->
                new SimpleStringProperty(
                        getter.apply(data.getValue())));

        return column;
    }

    private void assignDriver() {

        AppStore.CustomerOrder selectedOrder =
                table.getSelectionModel().getSelectedItem();

        if (selectedOrder == null) {
            showMessage("Please select an order first.");
            return;
        }

        if (!selectedOrder.getStatus().equals("Confirmed")) {
            showMessage(
                    "Only confirmed orders can be assigned to drivers.");
            return;
        }

        if (selectedOrder.getAssignedDriver() != null) {
            showMessage(
                    "This order already has an assigned driver.");
            return;
        }

        if (AppStore.get().drivers().isEmpty()) {
            showMessage(
                    "No drivers found. Add drivers from Drivers page first.");
            return;
        }

        Dialog<AssignmentInput> dialog = new Dialog<>();

        dialog.setTitle("Assign Driver");
        dialog.setHeaderText(
                "Select a strategy and enter delivery information");

        ButtonType assignType = new ButtonType(
                "Assign", ButtonBar.ButtonData.OK_DONE);

        dialog.getDialogPane()
                .getButtonTypes()
                .addAll(assignType, ButtonType.CANCEL);

        ComboBox<String> strategyBox = new ComboBox<>();
        strategyBox.getItems().addAll("Nearest", "Fastest");
        strategyBox.setValue("Nearest");

        TextField pickupXField = new TextField("0");
        TextField pickupYField = new TextField("0");
        TextField distanceField = new TextField("5");
        TextField weightField = new TextField("2");

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(12);
        form.setPadding(new Insets(15));

        form.addRow(0,
                new Label("Selection Strategy:"), strategyBox);

        form.addRow(1,
                new Label("Restaurant X (km):"), pickupXField);

        form.addRow(2,
                new Label("Restaurant Y (km):"), pickupYField);

        form.addRow(3,
                new Label("Delivery Distance (km):"), distanceField);

        form.addRow(4,
                new Label("Order Weight (kg):"), weightField);

        dialog.getDialogPane().setContent(form);

        Button assign = (Button) dialog
                .getDialogPane()
                .lookupButton(assignType);

        assign.addEventFilter(
                javafx.event.ActionEvent.ACTION,
                event -> {

                    try {

                        double x = Double.parseDouble(
                                pickupXField.getText().trim());

                        double y = Double.parseDouble(
                                pickupYField.getText().trim());

                        double distance = Double.parseDouble(
                                distanceField.getText().trim());

                        double weight = Double.parseDouble(
                                weightField.getText().trim());

                        if (!Double.isFinite(x)
                                || !Double.isFinite(y)
                                || !Double.isFinite(distance)
                                || !Double.isFinite(weight)
                                || distance < 0
                                || weight <= 0) {

                            throw new IllegalArgumentException(
                                    "Enter valid location, distance and weight.");
                        }

                    } catch (NumberFormatException ex) {

                        showMessage(
                                "Please enter valid numeric values.");
                        event.consume();

                    } catch (IllegalArgumentException ex) {

                        showMessage(ex.getMessage());
                        event.consume();
                    }
                });

        dialog.setResultConverter(button -> {

            if (button != assignType) {
                return null;
            }

            return new AssignmentInput(
                    strategyBox.getValue(),
                    Double.parseDouble(pickupXField.getText().trim()),
                    Double.parseDouble(pickupYField.getText().trim()),
                    Double.parseDouble(distanceField.getText().trim()),
                    Double.parseDouble(weightField.getText().trim())
            );
        });

        dialog.showAndWait().ifPresent(input -> {

            try {

                Driver selectedDriver =
                        AppStore.get().assignDriver(
                                selectedOrder,
                                input.strategy,
                                input.pickupX,
                                input.pickupY,
                                input.distance,
                                input.weight
                        );

                table.refresh();

                showMessage(
                        "Driver assigned successfully!\n\n" +
                        "Order: " + selectedOrder.id + "\n" +
                        "Driver: " + selectedDriver.getName() + "\n" +
                        "Driver ID: " + selectedDriver.getDriverId() + "\n" +
                        "Strategy: " + input.strategy + "\n" +
                        "Driver Status: Busy"
                );

            } catch (IllegalArgumentException
                    | IllegalStateException ex) {

                showMessage(ex.getMessage());
            }
        });
    }

    private void changeStatus(String newStatus) {

        AppStore.CustomerOrder selected =
                table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showMessage("Please select an order first.");
            return;
        }

        try {

            AppStore.get().changeOrderStatus(
                    selected, newStatus);

            table.refresh();

            showMessage(
                    "Order " + selected.id +
                    " status updated to " + newStatus);

        } catch (IllegalArgumentException
                | IllegalStateException ex) {

            showMessage(ex.getMessage());
        }
    }

    private void viewDetails() {

        AppStore.CustomerOrder order =
                table.getSelectionModel().getSelectedItem();

        if (order == null) {
            showMessage("Please select an order first.");
            return;
        }

        String driverInfo = order.getAssignedDriver() == null
                ? "Not Assigned"
                : order.getAssignedDriver().getName()
                  + " (ID: "
                  + order.getAssignedDriver().getDriverId()
                  + ")";

        showMessage(
                "Order: " + order.id +
                "\nCustomer: " + order.customer +
                "\nPhone: " + order.phone +
                "\nAddress: " + order.address +
                "\nRestaurant: " + order.restaurant +
                "\nItems: " + String.join(", ", order.items) +
                "\nPayment: " + order.paymentMethod +
                "\nTotal: ₪" + String.format("%.2f", order.total) +
                "\nStatus: " + order.getStatus() +
                "\nAssigned Driver: " + driverInfo +
                "\nStrategy: " + order.getSelectionStrategy()
        );
    }

    private void showMessage(String message) {

        Alert alert = new Alert(
                Alert.AlertType.INFORMATION);

        alert.setTitle("FoodOrbit");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private static class AssignmentInput {

        final String strategy;
        final double pickupX;
        final double pickupY;
        final double distance;
        final double weight;

        AssignmentInput(
                String strategy,
                double pickupX,
                double pickupY,
                double distance,
                double weight) {

            this.strategy = strategy;
            this.pickupX = pickupX;
            this.pickupY = pickupY;
            this.distance = distance;
            this.weight = weight;
        }
    }
}
