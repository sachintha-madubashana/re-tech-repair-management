package io.github.sachintha_madubashana.retech.retechrepairmanagement.model;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.AlertMessage;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
public class Notification {
    private String title;
    private String message;
    private AlertMessage.Type type;
}
