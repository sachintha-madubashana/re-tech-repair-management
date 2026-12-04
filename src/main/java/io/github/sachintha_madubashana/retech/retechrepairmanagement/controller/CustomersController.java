package io.github.sachintha_madubashana.retech.retechrepairmanagement.controller;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.RepairRecord;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.Pagination;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.table.DataColumn;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.table.DataTable;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.lang.reflect.Member;
import java.util.function.Function;

public class CustomersController {

    @FXML
    private VBox root;

    ObservableList<RepairRecord> repairRecords;

    @FXML
    private void initialize() {
        repairRecords = FXCollections.observableArrayList();
        repairRecords.add(new RepairRecord("R001", "In Progress", "John Doe", "1234567890", "Technician A", "Laptop", "Screen not working"));
        repairRecords.add(new RepairRecord("R002", "Completed", "Jane Smith", "0987654321", "Technician B", "Smartphone", "Battery issue"));
        repairRecords.add(new RepairRecord("R003", "Pending", "Alice Johnson", "5555555555", "Technician C", "Tablet", "Software crash"));
        repairRecords.add(new RepairRecord("R004", "In Progress", "Bob Brown", "1112223333", "Technician D", "Desktop", "Overheating"));
        repairRecords.add(new RepairRecord("R005", "Completed", "Charlie Davis", "4445556666", "Technician E", "Smartwatch", "Connectivity issue"));
        repairRecords.add(new RepairRecord("R006", "Pending", "David Evans", "7778889999", "Technician F", "Camera", "Lens malfunction"));
        repairRecords.add(new RepairRecord("R007", "In Progress", "Eve Foster", "2223334444", "Technician G", "Printer", "Paper jam"));
        repairRecords.add(new RepairRecord("R008", "Completed", "Frank Green", "8889990000", "Technician H", "Router", "Signal drop"));
        repairRecords.add(new RepairRecord("R009", "Pending", "Grace Harris", "3334445555", "Technician I", "Monitor", "Color distortion"));
        repairRecords.add(new RepairRecord("R010", "In Progress", "Hank Irving", "6667778888", "Technician J", "Keyboard", "Key not responding"));
        repairRecords.add(new RepairRecord("R011", "Completed", "Ivy Johnson", "9990001111", "Technician K", "Mouse", "Double-click issue"));
        repairRecords.add(new RepairRecord("R012", "Pending", "Jack King", "4445556666", "Technician L", "Headphones", "No sound"));
        repairRecords.add(new RepairRecord("R013", "In Progress", "Karen Lee", "1112223333", "Technician M", "Speaker", "Distorted audio"));
        repairRecords.add(new RepairRecord("R014", "Completed", "Leo Martin", "5556667777", "Technician N", "Microphone", "Static noise"));
        repairRecords.add(new RepairRecord("R015", "Pending", "Mia Nelson", "8889990000", "Technician O", "Projector", "Image flickering"));
        repairRecords.add(new RepairRecord("R016", "In Progress", "Nina Owens", "2223334444", "Technician P", "Scanner", "Paper feed issue"));
        repairRecords.add(new RepairRecord("R017", "Completed", "Oscar Parker", "7778889999", "Technician Q", "External Hard Drive", "Not recognized"));
        repairRecords.add(new RepairRecord("R018", "Pending", "Paula Quinn", "3334445555", "Technician R", "USB Flash Drive", "Corrupted files"));
        repairRecords.add(new RepairRecord("R019", "In Progress", "Quinn Roberts", "6667778888", "Technician S", "Graphics Tablet", "Pen not working"));
        repairRecords.add(new RepairRecord("R020", "Completed", "Ryan Scott", "9990001111", "Technician T", "VR Headset", "Tracking issue"));

        generateTable();
    }

    private void generateTable() {
        DataTable<RepairRecord> table = new DataTable<>();
        table.setMinHeight(360);

        table.addColumns(
                DataColumn.of("REPAIR ID", ((Function<RepairRecord, String>) RepairRecord::getRepairCode).andThen(String::toUpperCase)).width(100),
                DataColumn.of("CUSTOMER Name", RepairRecord::getCustomerName).width(170),
                DataColumn.of("CUSTOMER Contact", RepairRecord::getCustomerContact).width(170),
                DataColumn.of("TECHNICIAN", RepairRecord::getTechnician).width(170),
                DataColumn.of("DEVICE", RepairRecord::getDevice).width(170),
                DataColumn.of("FAULT DESCRIPTION", RepairRecord::getFaultDescription).width(250),
                DataColumn.of("REPAIR STATUS", RepairRecord::getRepairStatus).width(120)
        );

        table.setItems(repairRecords);

        Pagination pagination = new Pagination(10);

        pagination.currentPageProperty().addListener(
                (observable, oldPage, newPage) -> {
                    int page = newPage.intValue();
                    System.out.println("Current page: " + page);
                }
        );

        Label paginationLabel = new Label();
        paginationLabel.textProperty().bind(Bindings.size(repairRecords).asString(" %d records shown"));
        paginationLabel.getStyleClass().add("text-caption");
        paginationLabel.setAlignment(Pos.CENTER_LEFT);
        paginationLabel.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(paginationLabel, Priority.ALWAYS);

        HBox paginationContainer = new HBox();
        paginationContainer.setAlignment(Pos.CENTER);
        paginationContainer.getChildren().addAll(paginationLabel, pagination);

        table.setMaxHeight(Double.MAX_VALUE);
        VBox.setVgrow(table, Priority.ALWAYS);

        root.getChildren().addAll(table, paginationContainer);
    }
}