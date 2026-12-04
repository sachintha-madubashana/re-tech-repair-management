module io.github.sachintha_madubashana.retech.retechrepairmanagement {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.kordamp.ikonli.javafx;

    opens io.github.sachintha_madubashana.retech.retechrepairmanagement to javafx.fxml;
    exports io.github.sachintha_madubashana.retech.retechrepairmanagement;
    exports io.github.sachintha_madubashana.retech.retechrepairmanagement.controller;
    opens io.github.sachintha_madubashana.retech.retechrepairmanagement.controller to javafx.fxml;
}