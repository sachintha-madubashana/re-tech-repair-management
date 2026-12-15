package io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component;

import javafx.beans.property.StringProperty;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.feather.Feather;
import org.kordamp.ikonli.javafx.FontIcon;

public class StatsCard extends HBox {

    private final StackPane iconContainer;
    private final FontIcon icon;

    private final Label numberLabel;
    private final Label titleLabel;
    private final Label descriptionLabel;

    public StatsCard() {
        this("", "", "", "");
    }

    public StatsCard(Feather icon, String number, String title, String description) {
        this(icon.getDescription(), number, title, description);
    }

    public StatsCard(String iconLiteral, String number, String title, String description) {
        getStyleClass().add("stats-card");

        icon = new FontIcon();
        boolean hasIcon = iconLiteral != null && !iconLiteral.isBlank();
        if (hasIcon) {
            icon.setIconLiteral(iconLiteral);
        }
        icon.getStyleClass().add("stats-card-icon");

        iconContainer = new StackPane(icon);
        iconContainer.getStyleClass().add("stats-card-icon-container");
        iconContainer.setVisible(hasIcon);
        iconContainer.setManaged(hasIcon);

        numberLabel = new Label(number);
        numberLabel.getStyleClass().add("stats-card-number");

        titleLabel = new Label(title);
        titleLabel.getStyleClass().add("stats-card-title");
        titleLabel.setMaxWidth(Double.MAX_VALUE);

        descriptionLabel = new Label(description);
        descriptionLabel.getStyleClass().add("stats-card-description");
        descriptionLabel.setWrapText(true);

        HBox header = new HBox(titleLabel, iconContainer);
        header.getStyleClass().add("stats-card-header");
        header.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(titleLabel, Priority.ALWAYS);

        VBox content = new VBox(header, numberLabel, descriptionLabel);
        content.getStyleClass().add("stats-card-content");
        content.setAlignment(Pos.CENTER_LEFT);

        setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(content, Priority.ALWAYS);
        getChildren().add(content);
    }

    public String getTitle() {
        return titleLabel.getText();
    }

    public void setTitle(String title) {
        titleLabel.setText(title);
    }

    public String getNumber() {
        return numberLabel.getText();
    }

    public void setNumber(String number) {
        numberLabel.setText(number);
    }

    public String getDescription() {
        return descriptionLabel.getText();
    }

    public void setDescription(String description) {
        descriptionLabel.setText(description);
    }

    public void setDestructive(boolean destructive) {
        String destructiveStyleClass = "stats-card-destructive";
        if (destructive && !getStyleClass().contains(destructiveStyleClass)) {
            getStyleClass().add(destructiveStyleClass);
        } else if (!destructive) {
            getStyleClass().remove(destructiveStyleClass);
        }
    }

    public String getIcon() {
        return icon.getIconLiteral();
    }

    public void setIcon(String iconLiteral) {
        boolean hasIcon = iconLiteral != null && !iconLiteral.isBlank();
        icon.setIconLiteral(hasIcon ? iconLiteral : null);
        iconContainer.setVisible(hasIcon);
        iconContainer.setManaged(hasIcon);
    }

    public StringProperty titleProperty() {
        return titleLabel.textProperty();
    }

    public StringProperty numberProperty() {
        return numberLabel.textProperty();
    }

    public StringProperty descriptionProperty() {
        return descriptionLabel.textProperty();
    }

}
