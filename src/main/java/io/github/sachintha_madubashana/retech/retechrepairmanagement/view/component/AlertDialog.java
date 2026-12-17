package io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.DialogData;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Button;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.*;
import javafx.util.Duration;
import org.kordamp.ikonli.javafx.FontIcon;

public class AlertDialog {
    private static final double DIALOG_WIDTH = 360;
    private static final int MAX_DESCRIPTION_LINES = 5;
    private static final double DESCRIPTION_LINE_HEIGHT = 20;
    private static final double COLLAPSED_HEIGHT = MAX_DESCRIPTION_LINES * DESCRIPTION_LINE_HEIGHT;
    private static final double DIALOG_SCREEN_MARGIN = 80;
    private static final double ICON_CONTAINER_SIZE = 40;
    private static final double FOOTER_BUTTON_HEIGHT = 36;

    // UI Components
    private final Window owner;
    private final Dialog<Boolean> dialog = new Dialog<>();
    private final VBox content = new VBox();
    private final ScrollPane descriptionScrollContainer = new ScrollPane();
    private final VBox descriptionContainer = new VBox(6);
    private final Label titleLabel = new Label();
    private final Label descriptionLabel = new Label();
    private final Button expandButton = new Button();
    private final Button cancelButton = new Button();
    private final Button confirmButton = new Button();

    // State
    private Type type = Type.PRIMARY;
    private FontIcon icon;
    private String title;
    private String description;
    private Runnable onConfirm;
    private Runnable onCancel;
    private boolean expanded;
    private boolean contentInitialized;
    private double maxDialogHeight;
    private double maxDescriptionHeight;
    private Timeline descriptionAnimation;
    private ChangeListener<Number> descriptionHeightListener;

    public AlertDialog(Window owner, DialogData data) {
        this(owner);
        if (data != null) {
            setType(data.getType());
            setTitle(data.getTitle());
            setDescription(data.getDescription());
            setIcon(data.getIcon());
            setCancelText(data.getCancelButtonText());
            setConfirmText(data.getConfirmButtonText());
            onConfirm(data.getOnConfirm());
            onCancel(data.getOnCancel());
        }
    }

    public AlertDialog(Window owner) {
        this.owner = owner;
        initializeDialog(owner);
        initializeContent();
        initializeActions();
        applyType();
    }

    // Configure dialog window, modality, and owner.
    private void initializeDialog(Window owner) {
        calculateAvailableHeight(owner);
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.initStyle(StageStyle.TRANSPARENT);
        dialog.getDialogPane().getScene().setFill(Color.TRANSPARENT);
        dialog.getDialogPane().getStyleClass().add("alert-dialog-pane");

        if (owner != null) {
            dialog.initOwner(owner);
        }

        dialog.setResizable(false);
        dialog.getDialogPane().setContent(content);
    }

    // Set up dialog content nodes, base style
    private void initializeContent() {
        content.getStyleClass().add("alert-dialog");
        content.setAlignment(Pos.CENTER);
        content.setPrefWidth(DIALOG_WIDTH);
        content.setMaxWidth(DIALOG_WIDTH);

        titleLabel.getStyleClass().add("alert-dialog-title");
        titleLabel.setWrapText(true);
        titleLabel.setAlignment(Pos.CENTER);

        descriptionLabel.getStyleClass().add("alert-dialog-description");
        descriptionLabel.setWrapText(true);
        descriptionLabel.setAlignment(Pos.CENTER);
        descriptionLabel.setMaxWidth(Double.MAX_VALUE);

        descriptionScrollContainer.getStyleClass().add("alert-dialog-description-scroll-container");
        descriptionScrollContainer.setFitToWidth(true);
        descriptionScrollContainer.setFitToHeight(false);
        descriptionScrollContainer.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        descriptionScrollContainer.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        descriptionScrollContainer.setPannable(true);
        descriptionScrollContainer.setMinViewportHeight(0);
        descriptionScrollContainer.setMaxHeight(maxDescriptionHeight);

        descriptionContainer.setAlignment(Pos.CENTER);
        descriptionContainer.setFillWidth(true);

        expandButton.getStyleClass().add("alert-dialog-expand-button");
        expandButton.setVisible(false);
        expandButton.setManaged(false);
        expandButton.setOnAction(event -> toggleDescription());

        cancelButton.getStyleClass().add("alert-dialog-cancel-button");
        confirmButton.getStyleClass().add("alert-dialog-confirm-button");

        contentInitialized = true;
        rebuildContent();
    }

    // Initializes actions for cancel and confirm buttons
    private void initializeActions() {
        cancelButton.setOnAction(event -> {
            dialog.setResult(false);
            if (onCancel != null) {
                onCancel.run();
            }
            dialog.close();
        });

        confirmButton.setOnAction(event -> {
            if (onConfirm != null) {
                onConfirm.run();
            }
            dialog.setResult(true);
            dialog.close();
        });
    }

    // Rebuild dialog component from current configuration
    private void rebuildContent() {
        if (!contentInitialized) {
            return;
        }

        content.getChildren().clear();

        if (icon != null) {
            VBox iconContainer = new VBox(icon);

            iconContainer.getStyleClass().add("alert-dialog-icon-container");
            iconContainer.setAlignment(Pos.CENTER);
            iconContainer.setMinSize(ICON_CONTAINER_SIZE, ICON_CONTAINER_SIZE);
            iconContainer.setPrefSize(ICON_CONTAINER_SIZE, ICON_CONTAINER_SIZE);
            iconContainer.setMaxSize(ICON_CONTAINER_SIZE, ICON_CONTAINER_SIZE);
            content.getChildren().add(iconContainer);
        }

        titleLabel.setText(title == null ? "" : title);
        content.getChildren().add(titleLabel);
        descriptionContainer.getChildren().clear();

        if (description != null && !description.isBlank()) {
            descriptionLabel.setText(description);
            descriptionContainer.getChildren().add(descriptionLabel);

            updateDescriptionVisibility();

            descriptionScrollContainer.contentProperty().set(descriptionContainer);
            content.getChildren().add(descriptionScrollContainer);
            content.getChildren().add(expandButton);
        }

        HBox footer = createFooter();
        content.getChildren().add(footer);
        VBox.setMargin(footer, new Insets(0, -20, -20, -20));

        Platform.runLater(this::updateExpandButtonVisibility);

        applyType();
    }

    // Create footer section
    private HBox createFooter() {
        HBox footer = new HBox(8);

        footer.getStyleClass().add("alert-dialog-footer");
        footer.setAlignment(Pos.CENTER);
        footer.setFillHeight(true);

        cancelButton.setMaxWidth(Double.MAX_VALUE);
        confirmButton.setMaxWidth(Double.MAX_VALUE);
        cancelButton.setMinHeight(FOOTER_BUTTON_HEIGHT);
        confirmButton.setMinHeight(FOOTER_BUTTON_HEIGHT);
        cancelButton.setPrefHeight(FOOTER_BUTTON_HEIGHT);
        confirmButton.setPrefHeight(FOOTER_BUTTON_HEIGHT);

        cancelButton.setAlignment(Pos.CENTER);
        confirmButton.setAlignment(Pos.CENTER);

        HBox.setHgrow(cancelButton, Priority.ALWAYS);
        HBox.setHgrow(confirmButton, Priority.ALWAYS);

        footer.getChildren().setAll(cancelButton, confirmButton);

        return footer;
    }

    // Apply dialog type
    private void applyType() {
        content.getStyleClass().removeAll("alert-dialog-primary", "alert-dialog-destructive");

        if (type == Type.DESTRUCTIVE) {
            content.getStyleClass().add("alert-dialog-destructive");
            confirmButton.getStyleClass().remove("button-primary");
            confirmButton.getStyleClass().add("button-destructive");

        } else {
            content.getStyleClass().add("alert-dialog-primary");
            confirmButton.getStyleClass().remove("button-destructive");
            confirmButton.getStyleClass().add("button-primary");
        }
    }

    // Toggle button logic
    private void toggleDescription() {
        expanded = !expanded;
        expandButton.setText(expanded ? "Show less" : "Show more");

        double targetHeight = expanded ? maxDescriptionHeight : COLLAPSED_HEIGHT;
        animateDescriptionHeight(targetHeight);
    }

    private void animateDescriptionHeight(double targetHeight) {
        if (descriptionAnimation != null) {
            descriptionAnimation.stop();
            if (descriptionHeightListener != null) {
                descriptionScrollContainer.prefViewportHeightProperty().removeListener(descriptionHeightListener);
                descriptionHeightListener = null;
            }
        }

        double startHeight = descriptionScrollContainer.getPrefViewportHeight();
        if (!(dialog.getDialogPane().getScene().getWindow() instanceof Stage stage)) {
            descriptionScrollContainer.setPrefViewportHeight(targetHeight);
            return;
        }

        double startStageHeight = stage.getHeight();
        descriptionScrollContainer.setMaxHeight(maxDescriptionHeight);
        stage.setMaxHeight(maxDialogHeight);
        ChangeListener<Number> heightListener = (observable, oldValue, newValue) -> {
            double stageHeight = startStageHeight + newValue.doubleValue() - startHeight;
            stage.setHeight(Math.clamp(maxDialogHeight, 0, stageHeight));
            centerDialog(stage);
        };
        descriptionHeightListener = heightListener;
        descriptionScrollContainer.prefViewportHeightProperty().addListener(heightListener);

        descriptionAnimation = new Timeline(
                new KeyFrame(
                        Duration.millis(250),
                        new KeyValue(
                                descriptionScrollContainer.prefViewportHeightProperty(),
                                targetHeight,
                                Interpolator.EASE_BOTH
                        )
                )
        );
        descriptionAnimation.setOnFinished(event -> {
            descriptionScrollContainer.prefViewportHeightProperty().removeListener(heightListener);
            descriptionHeightListener = null;
            descriptionAnimation = null;
            descriptionScrollContainer.setMaxHeight(targetHeight);
            stage.sizeToScene();
            centerDialog(stage);
        });
        descriptionAnimation.play();
    }

    private void updateDescriptionVisibility() {
        if (description == null || description.isBlank()) {
            expandButton.setVisible(false);
            expandButton.setManaged(false);

            descriptionScrollContainer.setVisible(false);
            descriptionScrollContainer.setManaged(false);
            return;
        }

        descriptionScrollContainer.setVisible(true);
        descriptionScrollContainer.setManaged(true);

        double descriptionHeight = expanded ? maxDescriptionHeight : COLLAPSED_HEIGHT;
        descriptionScrollContainer.setPrefViewportHeight(descriptionHeight);
        descriptionScrollContainer.setMaxHeight(descriptionHeight);

        expandButton.setText(expanded ? "Show less" : "Show more");
        updateExpandButtonVisibility();
    }

    private void updateExpandButtonVisibility() {
        Platform.runLater(() -> {
            if (!dialog.isShowing()) {
                return;
            }

            descriptionScrollContainer.applyCss();
            descriptionContainer.applyCss();
            descriptionContainer.layout();

            double contentHeight = descriptionContainer.getBoundsInLocal().getHeight();
            boolean canExpand = contentHeight > COLLAPSED_HEIGHT + 1;

            expandButton.setVisible(canExpand);
            expandButton.setManaged(canExpand);

            if (!canExpand) {
                expanded = false;
                descriptionScrollContainer.setPrefViewportHeight(contentHeight);
                descriptionScrollContainer.setMaxHeight(contentHeight);
            }

            if (dialog.getDialogPane().getScene().getWindow() instanceof Stage stage) {
                stage.setMaxHeight(maxDialogHeight);
                stage.sizeToScene();
                if (canExpand) {
                    updateMaximumDescriptionHeight(stage);
                    stage.sizeToScene();
                }
                centerDialog(stage);
            }
        });
    }

    // Updates max height based on stage height.
    private void updateMaximumDescriptionHeight(Stage stage) {
        double currentDescriptionHeight = descriptionScrollContainer.getPrefViewportHeight();
        maxDescriptionHeight = Math.max(COLLAPSED_HEIGHT, currentDescriptionHeight + maxDialogHeight - stage.getHeight());
        descriptionScrollContainer.setMaxHeight(maxDescriptionHeight);
    }

    // Center dialog on stage
    private void centerDialog(Stage stage) {
        if (owner != null && owner.getWidth() > 0 && owner.getHeight() > 0) {
            stage.setX(owner.getX() + (owner.getWidth() - stage.getWidth()) / 2);
            stage.setY(owner.getY() + (owner.getHeight() - stage.getHeight()) / 2);
        }
    }

    private void calculateAvailableHeight(Window owner) {
        Rectangle2D bounds;
        if (owner != null) {
            var screens = Screen.getScreensForRectangle(
                    owner.getX(),
                    owner.getY(),
                    owner.getWidth(),
                    owner.getHeight()
            );
            bounds = screens.isEmpty()
                    ? Screen.getPrimary().getVisualBounds()
                    : screens.getFirst().getVisualBounds();

        } else {
            bounds = Screen.getPrimary().getVisualBounds();
        }

        double availableHeight = bounds.getHeight();
        if (owner != null && owner.getHeight() > 0) {
            availableHeight = Math.min(availableHeight, owner.getHeight());
        }

        maxDialogHeight = Math.max(0, availableHeight - DIALOG_SCREEN_MARGIN);
        maxDescriptionHeight = COLLAPSED_HEIGHT;
    }

    // Configuration Methods
    public AlertDialog setType(Type type) {
        this.type = type == null ? Type.PRIMARY : type;
        applyType();
        return this;
    }

    public AlertDialog setTitle(String title) {
        this.title = title;
        if (contentInitialized) {
            titleLabel.setText(title == null ? "" : title);
        }
        return this;
    }

    public AlertDialog setDescription(String description) {
        this.description = description;
        this.expanded = false;
        rebuildContent();
        return this;
    }

    public AlertDialog setIcon(FontIcon icon) {
        this.icon = icon;
        rebuildContent();
        return this;
    }

    public AlertDialog setCancelText(String text) {
        cancelButton.setText(text == null ? "Cancel" : text);
        return this;
    }

    public AlertDialog setConfirmText(String text) {
        confirmButton.setText(text == null ? "Confirm" : text);
        return this;
    }

    public AlertDialog onConfirm(Runnable action) {
        this.onConfirm = action;
        return this;
    }

    public AlertDialog onCancel(Runnable action) {
        this.onCancel = action;
        return this;
    }

    // Display methods
    public void show() {
        rebuildContent();
        dialog.show();
    }

    public boolean showAndWait() {
        rebuildContent();
        return dialog.showAndWait().orElse(false);
    }

    public void close() {
        dialog.close();
    }

    public enum Type {
        PRIMARY,
        DESTRUCTIVE
    }
}
