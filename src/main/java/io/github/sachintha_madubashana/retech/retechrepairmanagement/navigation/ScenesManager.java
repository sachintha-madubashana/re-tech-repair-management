package io.github.sachintha_madubashana.retech.retechrepairmanagement.navigation;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.Launcher;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.Route;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.PageHeader;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.control.Separator;
import javafx.scene.layout.BorderPane;
import lombok.extern.slf4j.Slf4j;
import org.kordamp.ikonli.feather.Feather;
import org.kordamp.ikonli.javafx.FontIcon;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Locale;

@Slf4j
public class ScenesManager {
    public static final String DASHBOARD = "dashboard";
    public static final String CUSTOMERS = "customers";
    public static final String DEVICE_INTAKE = "deviceIntake";
    public static final String REPAIR_MANAGEMENT = "repairManagement";
    public static final String SPARE_PARTS = "spareParts";
    public static final String PARTS_ALLOCATION = "partsAllocation";
    public static final String INVOICES_PAYMENTS = "invoicesPayments";
    public static final String REPAIR_HISTORY = "repairHistory";
    public static final String REPORTS = "reports";
    private final HashMap<String, Route> scenes = new HashMap<>();

    public ScenesManager() {
        String date = LocalDate.now(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy", Locale.ENGLISH));
        scenes.put(DASHBOARD, new Route(DASHBOARD, "view/dashboard-view.fxml", "Dashboard", "Welcome back. Today is " + date, new FontIcon(Feather.GRID)));
        scenes.put(CUSTOMERS, new Route(CUSTOMERS, "view/customers-view.fxml", "Customers", "View and manage repair customers.", new FontIcon(Feather.USERS)));
        scenes.put(DEVICE_INTAKE, new Route(DEVICE_INTAKE, "view/device-intake-view.fxml", "Device Intake", "Register devices submitted for repair.", new FontIcon(Feather.SMARTPHONE)));
        scenes.put(REPAIR_MANAGEMENT, new Route(REPAIR_MANAGEMENT, "view/repair-management-view.fxml", "Repair Management", "Manage repair jobs and their progress.", new FontIcon(Feather.TOOL)));
        scenes.put(SPARE_PARTS, new Route(SPARE_PARTS, "view/spare-parts-view.fxml", "Spare Parts", "Manage spare parts inventory.", new FontIcon(Feather.BOX)));
        scenes.put(PARTS_ALLOCATION, new Route(PARTS_ALLOCATION, "view/parts-allocation-view.fxml", "Parts Allocation", "Allocate spare parts to repair jobs.", new FontIcon(Feather.LINK)));
        scenes.put(INVOICES_PAYMENTS, new Route(INVOICES_PAYMENTS, "view/invoices-payments-view.fxml", "Invoices & Payments", "Review invoices and customer payments.", new FontIcon(Feather.CREDIT_CARD)));
        scenes.put(REPAIR_HISTORY, new Route(REPAIR_HISTORY, "view/repair-history-view.fxml", "Repair History", "Review completed and past repairs.", new FontIcon(Feather.ROTATE_CCW)));
        scenes.put(REPORTS, new Route(REPORTS, "view/reports-view.fxml", "Reports", "Review repair-management reports.", new FontIcon(Feather.BAR_CHART_2)));
    }


    public void replaceScene(BorderPane contentArea, String scene) {
        if (scenes.containsKey(scene)) {
            Node currentCenter = contentArea.getCenter();
            if (currentCenter != null && scene.equals(currentCenter.getProperties().get("viewName"))) {
                return;
            }

            Route route = scenes.get(scene);
            FXMLLoader fxmlLoader = new FXMLLoader(Launcher.class.getResource(route.getUrl()));
            try {
                Node newNode = fxmlLoader.load();
                newNode.getProperties().put("viewName", route.getViewName());
                contentArea.setCenter(newNode);
                addPageHeader(contentArea, route.getTitle(), route.getSubtitle());
            } catch (Exception e) {
                log.error("Failed to load scene '{}'.", scene, e);
            }
        }
    }

    private void addPageHeader(BorderPane contentArea, String title, String subtitle) {
        PageHeader pageHeader = new PageHeader("ReTech - Repair Management System".toUpperCase(), title, subtitle);
        pageHeader.setPadding(new Insets(24, 24, 0, 24));
        Separator separator = new Separator(Orientation.HORIZONTAL);
        separator.setPadding(new Insets(0, 0, 8, 0));
        pageHeader.getChildren().add(separator);
        contentArea.setTop(pageHeader);
    }

    public FontIcon getIcon(String viewName) {
        return scenes.get(viewName).getIcon();
    }
}
