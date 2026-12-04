package io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component;

import javafx.beans.binding.Bindings;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import lombok.Getter;
import lombok.Setter;

public class PageHeader extends VBox {

    @Setter
    @Getter
    private String placeholder;
    @Setter
    @Getter
    private String title;
    @Setter
    @Getter
    private String subtitle;

    public PageHeader() {
        this("This is placeholder", "This is title", "This is subtitle");
    }

    public PageHeader(String placeholder, String title, String subtitle) {
        this.placeholder = placeholder;
        this.title = title;
        this.subtitle = subtitle;

        initialize();
    }

    private void initialize() {
        getStyleClass().add("page-header");

        Label placeholderLabel = new Label();
        placeholderLabel.textProperty().bind(Bindings.createStringBinding(() -> placeholder));
        placeholderLabel.getStyleClass().add("page-header-placeholder");

        Label titleLabel = new Label();
        titleLabel.textProperty().bind(Bindings.createStringBinding(() -> title));
        titleLabel.getStyleClass().add("page-header-title");

        Label subtitleLabel = new Label();
        subtitleLabel.textProperty().bind(Bindings.createStringBinding(() -> subtitle));
        subtitleLabel.getStyleClass().add("page-header-subtitle");

        setSpacing(4);

        getChildren().addAll(placeholderLabel, titleLabel, subtitleLabel);
    }

}
