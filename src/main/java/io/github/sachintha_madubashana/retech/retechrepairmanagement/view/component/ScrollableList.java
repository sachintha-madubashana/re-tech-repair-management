package io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.feather.Feather;

import java.util.function.Function;

public class ScrollableList<T> extends VBox {

    private final ListView<T> listView;
    private HBox header;
    private Node columnHeader;

    public ScrollableList(ObservableList<T> items, Function<T, Node> itemFactory) {
        getStyleClass().setAll("scrollable-list");

        listView = new ListView<>(items);
        listView.getStyleClass().setAll("scrollable-list-view");

        listView.setCellFactory(cellListView -> new ListCell<>() {
            {
                widthProperty().addListener((observable, oldWidth, newWidth) -> {
                    if (getGraphic() instanceof Region region) {
                        region.setPrefWidth(Math.max(0, newWidth.doubleValue() - 2));
                    }
                });
            }

            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    Node row = itemFactory.apply(item);
                    if (row instanceof Region region) {
                        region.setMaxWidth(Double.MAX_VALUE);
                        region.setPrefWidth(Math.max(0, getWidth() - 2));
                    }
                    setGraphic(row);
                    setText(null);
                }
            }
        });

        VBox.setVgrow(listView, Priority.ALWAYS);
        getChildren().add(listView);

        //Empty State
        EmptyInfoCard emptyInfoCard = new EmptyInfoCard("No items to display", "There are no items available in this list.", Feather.SLASH, InfoCard.LayoutType.LARGE);
        listView.setPlaceholder(emptyInfoCard);
        listView.getItems().addListener((javafx.collections.ListChangeListener<T>) change -> {
            if (listView.getItems().isEmpty()) {
                getChildren().add(emptyInfoCard);
            } else {
                getChildren().remove(emptyInfoCard);
            }
        });
    }

    public ScrollableList(Function<T, Node> itemFactory) {
        this(FXCollections.observableArrayList(), itemFactory);
    }

    public void setHeaderText(String text) {
        setHeaderText(text, null);
    }

    public void setHeaderText(String text, Button headerButton) {
        if (header != null) {
            getChildren().remove(header);
        }

        header = createHeader(text, headerButton);
        getChildren().addFirst(header);
    }

    public void removeHeader() {
        if (header != null) {
            getChildren().remove(header);
            header = null;
        }
    }

    public void setColumnHeader(Node columnHeader) {
        if (this.columnHeader != null) {
            getChildren().remove(this.columnHeader);
        }

        this.columnHeader = columnHeader;
        if (columnHeader != null) {
            int index = header == null ? 0 : getChildren().indexOf(header) + 1;
            getChildren().add(index, columnHeader);
        }
    }

    private HBox createHeader(String text, Button headerButton) {
        Label title = new Label(text);
        title.getStyleClass().setAll("scrollable-list-header-title");

        HBox headerHBox = new HBox();
        headerHBox.getStyleClass().setAll("scrollable-list-header");
        headerHBox.setAlignment(Pos.CENTER_LEFT);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        headerHBox.getChildren().addAll(title, spacer);

        if (headerButton != null) {
            headerButton.getStyleClass().setAll("scrollable-list-header-button");
            headerHBox.getChildren().add(headerButton);
        }

        return headerHBox;
    }

    public void setItems(ObservableList<T> newItems) {
        listView.setItems(newItems);
    }

    public void addItems(ObservableList<T> newItems) {
        listView.getItems().addAll(newItems);
    }

    public void addItem(T item) {
        listView.getItems().add(item);
    }

    public boolean removeItem(T item) {
        return listView.getItems().remove(item);
    }

    public void clearItems() {
        listView.getItems().clear();
    }

    public int getItemCount() {
        return listView.getItems().size();
    }

    public ListView<T> getListView() {
        return listView;
    }

    public ObservableList<T> getItems() {
        return listView.getItems();
    }

    public T getSelectedItem() {
        return listView.getSelectionModel().getSelectedItem();
    }

    public void unSelectItem() {
        listView.getSelectionModel().clearSelection();
    }
}