module io.github.sachintha_madubashana.retech.retechrepairmanagement {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.ikonli.feather;
    requires org.hibernate.orm.core;
    requires jakarta.persistence;
    requires static lombok;
    requires password4j;
    requires modelmapper;
    requires java.naming;
    requires mysql.connector.j;
    requires java.desktop;
    requires net.sf.jasperreports.core;
    requires org.slf4j;
    requires ch.qos.logback.classic;

    opens io.github.sachintha_madubashana.retech.retechrepairmanagement to javafx.fxml;
    opens io.github.sachintha_madubashana.retech.retechrepairmanagement.controller to javafx.fxml;
    opens io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component to javafx.fxml;
    opens io.github.sachintha_madubashana.retech.retechrepairmanagement.database.entity to org.hibernate.orm.core, modelmapper;

    exports io.github.sachintha_madubashana.retech.retechrepairmanagement;
    exports io.github.sachintha_madubashana.retech.retechrepairmanagement.controller;
    exports io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component;
    exports io.github.sachintha_madubashana.retech.retechrepairmanagement.common.result;
    exports io.github.sachintha_madubashana.retech.retechrepairmanagement.model;
}