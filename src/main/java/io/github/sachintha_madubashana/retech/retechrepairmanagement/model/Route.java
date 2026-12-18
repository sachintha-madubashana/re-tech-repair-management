package io.github.sachintha_madubashana.retech.retechrepairmanagement.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.kordamp.ikonli.javafx.FontIcon;

import java.io.Serializable;

@AllArgsConstructor
@Getter
@Setter
public class Route implements Serializable {
    private String viewName;
    private String url;
    private String title;
    private String subtitle;
    private FontIcon icon;
}
