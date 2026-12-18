package io.github.sachintha_madubashana.retech.retechrepairmanagement.controller;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.Launcher;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.event.ContentDialogEvent;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.event.DialogEvent;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.event.NavigationEvent;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.event.NotificationEvent;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.manager.DialogManager;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.manager.NotificationManager;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.DialogData;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.Notification;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.navigation.ScenesManager;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.navigation.WindowManager;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.AlertDialog;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.AlertMessage;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.notification.ForegroundOverlay;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.notification.NotificationOverlay;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import lombok.extern.slf4j.Slf4j;
import org.kordamp.ikonli.feather.Feather;
import org.kordamp.ikonli.javafx.FontIcon;

import java.io.IOException;
import java.util.Objects;

@Slf4j
public class MainController {
    private final ScenesManager scenesManager;

    private NotificationManager notificationManager;
    private DialogManager dialogManager;

    @FXML
    private StackPane rootPane;
    @FXML
    private StackPane foregroundPane;
    @FXML
    private BorderPane backgroundPane;
    @FXML
    private BorderPane contentArea;
    @FXML
    private ImageView logoImage;
    @FXML
    private ScrollPane sidebarScroll;
    @FXML
    private Button dashboardBtn;
    @FXML
    private Button customersBtn;
    @FXML
    private Button deviceIntakeBtn;
    @FXML
    private Button repairManagementBtn;
    @FXML
    private Button sparePartsBtn;
    @FXML
    private Button partsAllocationBtn;
    @FXML
    private Button invoicesPaymentsBtn;
    @FXML
    private Button repairHistoryBtn;
    @FXML
    private Button reportsBtn;
    @FXML
    private Button userBtn;
    @FXML
    private Button signOutBtn;

    public MainController() {
        this.scenesManager = new ScenesManager();
    }

    @FXML
    private void initialize() {
        initializeEvents();
        initializeNavigation();

        logoImage.setImage(new Image(Objects.requireNonNull(Launcher.class.getResourceAsStream("icon/icon.png"))));
        configureSidebarScroll(sidebarScroll);

        ImageView userIcon = new ImageView(String.valueOf(Launcher.class.getResource("image/user.png")));
        userIcon.setFitWidth(18);
        userIcon.setFitHeight(18);
        userIcon.setPreserveRatio(true);

        StackPane avatarContainer = new StackPane(userIcon);
        avatarContainer.getStyleClass().add("sidebar-avatar");
        userBtn.setGraphic(avatarContainer);

        navigate(ScenesManager.DASHBOARD);

        ForegroundOverlay overlay = new NotificationOverlay();
        StackPane.setAlignment(overlay.getContainer(), Pos.BOTTOM_RIGHT);
        StackPane.setMargin(overlay.getContainer(), new Insets(20));
        foregroundPane.getChildren().add(overlay.getContainer());
        notificationManager = new NotificationManager(overlay);

        this.dialogManager = new DialogManager(rootPane);
    }

    private void initializeNavigation() {
        dashboardBtn.setOnAction(actionEvent -> navigate(ScenesManager.DASHBOARD));
        customersBtn.setOnAction(actionEvent -> navigate(ScenesManager.CUSTOMERS));
        deviceIntakeBtn.setOnAction(actionEvent -> navigate(ScenesManager.DEVICE_INTAKE));
        repairManagementBtn.setOnAction(actionEvent -> navigate(ScenesManager.REPAIR_MANAGEMENT));
        sparePartsBtn.setOnAction(actionEvent -> navigate(ScenesManager.SPARE_PARTS));
        partsAllocationBtn.setOnAction(actionEvent -> navigate(ScenesManager.PARTS_ALLOCATION));
        invoicesPaymentsBtn.setOnAction(actionEvent -> navigate(ScenesManager.INVOICES_PAYMENTS));
        repairHistoryBtn.setOnAction(actionEvent -> navigate(ScenesManager.REPAIR_HISTORY));
        reportsBtn.setOnAction(actionEvent -> navigate(ScenesManager.REPORTS));
        signOutBtn.setOnAction(event -> signOut());
    }

    private void initializeEvents() {
        rootPane.addEventHandler(NavigationEvent.NAVIGATE, event -> {
            navigate(event.getTargetScene());
            event.consume();
        });

        rootPane.addEventHandler(NotificationEvent.NOTIFICATION, event -> {
            showAlert(event.getTargetNotification());
            event.consume();
        });

        rootPane.addEventHandler(DialogEvent.DIALOG_EVENT, event -> {
            showDialog(event.getTargetDialogData());
            event.consume();
        });

        rootPane.addEventHandler(ContentDialogEvent.CONTENT_DIALOG, event -> {
            dialogManager.showContentDialog(event.getContent());
            event.consume();
        });
    }

    private void signOut() {
        rootPane.fireEvent(new DialogEvent(new DialogData(
                AlertDialog.Type.PRIMARY,
                "Sign Out",
                "Are you sure you want to sign out? ",
                new FontIcon(Feather.LOG_OUT),
                "Sign Out",
                "Cancel",
                () -> {
                    Stage currentStage = (Stage) signOutBtn.getScene().getWindow();
                    currentStage.close();
                    try {
                        new WindowManager().openLoginStage();
                    } catch (IOException exception) {
                        log.error("Failed to reopen the login window during sign-out.", exception);
                    }
                },
                () -> {
                    showAlert(new Notification("Sign-out canceled", "You have canceled the sign-out process.", AlertMessage.Type.INFO));
                })
        ));
    }

    // Navigates to the specified scene and updates the active navigation button
    private void navigate(String sceneName) {
        scenesManager.replaceScene(contentArea, sceneName);

        Button selectedButton = getNavigationButton(sceneName);
        if (selectedButton == null || contentArea.getCenter() == null
                || !sceneName.equals(contentArea.getCenter().getProperties().get("viewName"))) {
            return;
        }

        for (Button navigationButton : new Button[]{
                dashboardBtn,
                customersBtn,
                deviceIntakeBtn,
                repairManagementBtn,
                sparePartsBtn,
                partsAllocationBtn,
                invoicesPaymentsBtn,
                repairHistoryBtn,
                reportsBtn
        }) {
            navigationButton.getStyleClass().remove("active");
        }
        selectedButton.getStyleClass().add("active");
    }

    private Button getNavigationButton(String sceneName) {
        return switch (sceneName) {
            case ScenesManager.DASHBOARD -> dashboardBtn;
            case ScenesManager.CUSTOMERS -> customersBtn;
            case ScenesManager.DEVICE_INTAKE -> deviceIntakeBtn;
            case ScenesManager.REPAIR_MANAGEMENT -> repairManagementBtn;
            case ScenesManager.SPARE_PARTS -> sparePartsBtn;
            case ScenesManager.PARTS_ALLOCATION -> partsAllocationBtn;
            case ScenesManager.INVOICES_PAYMENTS -> invoicesPaymentsBtn;
            case ScenesManager.REPAIR_HISTORY -> repairHistoryBtn;
            case ScenesManager.REPORTS -> reportsBtn;
            default -> null;
        };
    }

    // Smoothing the scrolling
    private void configureSidebarScroll(ScrollPane scrollPane) {
        scrollPane.addEventFilter(ScrollEvent.SCROLL, event -> {
            double newValue = scrollPane.getVvalue() - event.getDeltaY() * 0.0015;
            scrollPane.setVvalue(Math.clamp(newValue, 0, 1));
            event.consume();
        });
    }

    // Displays notification
    private void showAlert(Notification notification) {
        notificationManager.showNotification(notification);
    }

    // Displays dialog
    private void showDialog(DialogData dialogData) {
        dialogManager.showDialog(dialogData);
    }
}
