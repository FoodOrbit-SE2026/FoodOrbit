
package com.foodorbit.presentation;

import static org.junit.jupiter.api.Assertions.*;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

class FoodOrbitAppTest {

    @BeforeAll
    static void initializeJavaFX() throws Exception {

        CountDownLatch latch = new CountDownLatch(1);

        Platform.startup(latch::countDown);
        Platform.setImplicitExit(false);

        assertTrue(
                latch.await(10, TimeUnit.SECONDS),
                "JavaFX Toolkit did not start"
        );
    }

    @Test
    void shouldCreateFoodOrbitAppSuccessfully() {

        FoodOrbitApp app = new FoodOrbitApp();

        assertNotNull(app);
    }

    @Test
    void shouldDisplayFoodOrbitDashboard() throws Exception {

        runOnJavaFX(stage -> {

            BorderPane root = getRoot(stage);

            assertEquals(
                    "FoodOrbit • Delivery Management Studio",
                    stage.getTitle()
            );

            assertNotNull(stage.getScene());
            assertTrue(stage.isShowing());

            assertEquals(
                    "Dashboard",
                    getPageTitle(root).getText()
            );

            assertTrue(
                    getNavigationButton(root, "Dashboard")
                            .getStyleClass()
                            .contains("sidebar-button-active")
            );

            assertNotNull(getPageContent(root));
        });
    }

    @Test
    void shouldNavigateToOrdersPage() throws Exception {

        testNavigation("Orders");
    }

    @Test
    void shouldNavigateToDriversPage() throws Exception {

        testNavigation("Drivers");
    }

    @Test
    void shouldNavigateToPaymentsPage() throws Exception {

        testNavigation("Payments");
    }

    @Test
    void shouldNavigateToNotificationsPage() throws Exception {

        testNavigation("Notifications");
    }

    @Test
    void shouldReturnToDashboardAfterNavigatingToOrders()
            throws Exception {

        runOnJavaFX(stage -> {

            BorderPane root = getRoot(stage);

            Button dashboardButton =
                    getNavigationButton(root, "Dashboard");

            Button ordersButton =
                    getNavigationButton(root, "Orders");

            ordersButton.fire();

            assertEquals(
                    "Orders",
                    getPageTitle(root).getText()
            );

            assertTrue(
                    ordersButton.getStyleClass()
                            .contains("sidebar-button-active")
            );

            dashboardButton.fire();

            assertEquals(
                    "Dashboard",
                    getPageTitle(root).getText()
            );

            assertTrue(
                    dashboardButton.getStyleClass()
                            .contains("sidebar-button-active")
            );

            assertFalse(
                    ordersButton.getStyleClass()
                            .contains("sidebar-button-active")
            );

            assertNotNull(getPageContent(root));
        });
    }

    private void testNavigation(String expectedPage)
            throws Exception {

        runOnJavaFX(stage -> {

            BorderPane root = getRoot(stage);

            Button button =
                    getNavigationButton(root, expectedPage);

            assertNotNull(button);

            button.fire();

            assertEquals(
                    expectedPage,
                    getPageTitle(root).getText()
            );

            assertTrue(
                    button.getStyleClass()
                            .contains("sidebar-button-active")
            );

            assertNotNull(getPageContent(root));

            assertEquals(
                    1,
                    getPageHost(root).getChildren().size()
            );
        });
    }

    private BorderPane getRoot(Stage stage) {

        assertNotNull(stage.getScene());

        assertInstanceOf(
                BorderPane.class,
                stage.getScene().getRoot()
        );

        return (BorderPane) stage.getScene().getRoot();
    }

    private Button getNavigationButton(
            BorderPane root,
            String pageName) {

        assertInstanceOf(VBox.class, root.getLeft());

        VBox sidebar = (VBox) root.getLeft();

        for (Node node : sidebar.getChildren()) {

            if (node instanceof Button button) {

                String text = button.getText().trim();

                if (text.equals(pageName)
                        || text.endsWith(" " + pageName)) {

                    return button;
                }
            }
        }

        fail("Navigation button not found: " + pageName);

        return null;
    }

    private Label getPageTitle(BorderPane root) {

        assertInstanceOf(VBox.class, root.getCenter());

        VBox workspace = (VBox) root.getCenter();

        assertFalse(workspace.getChildren().isEmpty());

        assertInstanceOf(
                HBox.class,
                workspace.getChildren().get(0)
        );

        HBox topbar =
                (HBox) workspace.getChildren().get(0);

        assertFalse(topbar.getChildren().isEmpty());

        assertInstanceOf(
                VBox.class,
                topbar.getChildren().get(0)
        );

        VBox heading =
                (VBox) topbar.getChildren().get(0);

        assertFalse(heading.getChildren().isEmpty());

        assertInstanceOf(
                Label.class,
                heading.getChildren().get(0)
        );

        return (Label) heading.getChildren().get(0);
    }

    private StackPane getPageHost(BorderPane root) {

        assertInstanceOf(VBox.class, root.getCenter());

        VBox workspace = (VBox) root.getCenter();

        assertTrue(workspace.getChildren().size() >= 2);

        assertInstanceOf(
                StackPane.class,
                workspace.getChildren().get(1)
        );

        return (StackPane) workspace.getChildren().get(1);
    }

    private Node getPageContent(BorderPane root) {

        StackPane host = getPageHost(root);

        assertEquals(1, host.getChildren().size());

        Node page = host.getChildren().get(0);

        assertNotNull(page);

        return page;
    }

    private void runOnJavaFX(
            StageAssertion assertion) throws Exception {

        CountDownLatch latch = new CountDownLatch(1);

        AtomicReference<Throwable> error =
                new AtomicReference<>();

        Platform.runLater(() -> {

            Stage stage = null;

            try {

                stage = new Stage();

                FoodOrbitApp app = new FoodOrbitApp();

                app.start(stage);

                assertion.verify(stage);

            } catch (Throwable exception) {

                error.set(exception);

            } finally {

                if (stage != null) {
                    stage.close();
                }

                latch.countDown();
            }
        });

        assertTrue(
                latch.await(15, TimeUnit.SECONDS),
                "JavaFX test timed out"
        );

        if (error.get() != null) {
            fail("JavaFX test failed", error.get());
        }
    }

    @FunctionalInterface
    private interface StageAssertion {

        void verify(Stage stage) throws Exception;
    }
}
