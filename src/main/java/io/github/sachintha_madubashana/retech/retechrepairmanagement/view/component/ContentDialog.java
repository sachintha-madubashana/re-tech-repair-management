package io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.Launcher;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Dialog;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.*;

import java.io.IOException;
import java.util.Objects;

public class ContentDialog {
    private static final double WINDOW_MARGIN = 32;
    private static final double HEADER_HEIGHT = 48;

    private final Window owner;
    private final Dialog<Boolean> dialog = new Dialog<>();

    @FXML
    private ScrollPane contentScrollPane;
    @FXML
    private VBox contentContainer;
    @FXML
    private Button closeButton;

    public ContentDialog(Window owner) {
        this.owner = owner;
        FXMLLoader loader = new FXMLLoader(Objects.requireNonNull(Launcher.class.getResource("view/component/content-dialog.fxml")));

        try {
            loader.setController(this);
            dialog.getDialogPane().setContent(loader.load());
        } catch (IOException e) {
            throw new RuntimeException("Failed to load ContentDialog FXML.", e);
        }

        dialog.getDialogPane().getStyleClass().add("content-dialog-pane");
        dialog.getDialogPane().getButtonTypes().clear();

        dialog.initStyle(StageStyle.TRANSPARENT);
        dialog.initModality(Modality.APPLICATION_MODAL);
        if (owner != null) {
            dialog.initOwner(owner);
        }

        dialog.setResizable(true);
        dialog.setOnShown(event -> configureWindow());
    }

    public ContentDialog(Window owner, Node content) {
        this(owner);
        setContent(content);
    }

    public Node getContent() {
        return contentContainer.getChildren().isEmpty() ? null : contentContainer.getChildren().getFirst();
    }

    public void setContent(Node content) {
        contentContainer.getChildren().setAll(Objects.requireNonNull(content));
    }

    @FXML
    private void initialize() {
        VBox.setVgrow(contentScrollPane, Priority.ALWAYS);

        closeButton.setOnAction(event -> {
            dialog.setResult(true);
            dialog.close();
        });
    }

    public void show() {
        dialog.show();
    }

    public boolean showAndWait() {
        return dialog.showAndWait().orElse(false);
    }

    public void close() {
        dialog.close();
    }

    private void configureWindow() {
        Scene scene = dialog.getDialogPane().getScene();
        if (scene == null) {
            return;
        }
        scene.setFill(Color.TRANSPARENT);

        if (!(scene.getWindow() instanceof Stage stage)) {
            return;
        }

        Rectangle2D bounds = owner == null
                ? Screen.getPrimary().getVisualBounds()
                : new Rectangle2D(owner.getX(), owner.getY(), owner.getWidth(), owner.getHeight());
        double maxWidth = Math.max(1, bounds.getWidth() - WINDOW_MARGIN);
        double maxHeight = Math.max(1, bounds.getHeight() - WINDOW_MARGIN);

        stage.setMinWidth(1);
        stage.setMinHeight(1);
        stage.setMaxWidth(maxWidth);
        stage.setMaxHeight(maxHeight);
        dialog.getDialogPane().setMaxSize(maxWidth, maxHeight);
        contentScrollPane.setMaxHeight(Math.max(1, maxHeight - HEADER_HEIGHT));

        stage.sizeToScene();
        stage.setX(bounds.getMinX() + (bounds.getWidth() - stage.getWidth()) / 2);
        stage.setY(bounds.getMinY() + (bounds.getHeight() - stage.getHeight()) / 2);
    }
}