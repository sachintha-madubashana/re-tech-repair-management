package io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.css.PseudoClass;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.ProgressIndicator;

public class LoadingButton extends Button {
    private static final PseudoClass LOADING_PSEUDO_CLASS = PseudoClass.getPseudoClass("loading");

    private final BooleanProperty loading = new SimpleBooleanProperty(this, "loading", false);
    private final ProgressIndicator progressIndicator = new ProgressIndicator();
    private Node normalGraphic;
    private ContentDisplay normalContentDisplay;
    private boolean updatingGraphic;

    public LoadingButton() {
        getStyleClass().add("loading-button");

        progressIndicator.setProgress(ProgressIndicator.INDETERMINATE_PROGRESS);
        progressIndicator.setPrefSize(16, 16);
        progressIndicator.getStyleClass().add("loading-button-indicator");

        loading.addListener((observable, wasLoading, isLoading) -> updateLoadingState(isLoading));
        graphicProperty().addListener((observable, oldGraphic, newGraphic) -> {
            if (!updatingGraphic && isLoading()) {
                normalGraphic = newGraphic;
                setGraphicInternally(progressIndicator);
            }
        });

        addEventFilter(ActionEvent.ACTION, event -> {
            if (isLoading()) {
                event.consume();
            }
        });
    }

    public boolean isLoading() {
        return loading.get();
    }

    public void setLoading(boolean loading) {
        this.loading.set(loading);
    }

    public BooleanProperty loadingProperty() {
        return loading;
    }

    private void updateLoadingState(boolean isLoading) {
        pseudoClassStateChanged(LOADING_PSEUDO_CLASS, isLoading);
        if (isLoading) {
            normalGraphic = getGraphic();
            normalContentDisplay = getContentDisplay();
            setContentDisplay(ContentDisplay.LEFT);
            setGraphicInternally(progressIndicator);
        } else {
            setGraphicInternally(normalGraphic);
            normalGraphic = null;
            setContentDisplay(normalContentDisplay);
            normalContentDisplay = null;
        }
    }

    private void setGraphicInternally(Node graphic) {
        updatingGraphic = true;
        try {
            setGraphic(graphic);
        } finally {
            updatingGraphic = false;
        }
    }
}