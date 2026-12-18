package io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.table;

import javafx.geometry.Pos;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.util.Callback;
import lombok.Getter;

import java.util.function.Function;

@Getter
public class DataColumn<T, V> {

    // Getters
    private final String title;
    private final Function<T, V> valueProvider;

    private double width = 150;
    private double minWidth = 50;
    private double maxWidth = Double.MAX_VALUE;

    private Pos alignment = Pos.CENTER_LEFT;

    private boolean sortable = true;
    private boolean resizable = true;

    private Callback<TableColumn<T, V>, TableCell<T, V>> cellFactory;

    public DataColumn(String title, Function<T, V> valueProvider) {
        this.title = title;
        this.valueProvider = valueProvider;
    }

    // Factory
    public static <T, V> DataColumn<T, V> of(String title, Function<T, V> valueProvider) {
        return new DataColumn<>(title, valueProvider);
    }
    
    public static <T> DataColumn<T, T> actions(String title, Callback<TableColumn<T, T>, TableCell<T, T>> cellFactory) {
        return new DataColumn<T, T>(title, Function.identity())
                .sortable(false)
                .alignment(Pos.CENTER)
                .cellFactory(cellFactory);
    }

    // Configuration
    public DataColumn<T, V> width(double width) {
        this.width = width;
        return this;
    }

    public DataColumn<T, V> minWidth(double minWidth) {
        this.minWidth = minWidth;
        return this;
    }

    public DataColumn<T, V> maxWidth(double maxWidth) {
        this.maxWidth = maxWidth;
        return this;
    }

    public DataColumn<T, V> alignment(Pos alignment) {
        this.alignment = alignment;
        return this;
    }

    public DataColumn<T, V> sortable(boolean sortable) {
        this.sortable = sortable;
        return this;
    }

    public DataColumn<T, V> resizable(boolean resizable) {
        this.resizable = resizable;
        return this;
    }

    public DataColumn<T, V> cellFactory(Callback<TableColumn<T, V>, TableCell<T, V>> cellFactory) {
        this.cellFactory = cellFactory;
        return this;
    }

}
