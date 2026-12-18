package io.github.sachintha_madubashana.retech.retechrepairmanagement.model;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.AlertDialog;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.kordamp.ikonli.javafx.FontIcon;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DialogData {
    private AlertDialog.Type type;
    private String title;
    private String description;
    private FontIcon icon;
    private String confirmButtonText;
    private String cancelButtonText;
    private Runnable onConfirm;
    private Runnable onCancel;
}
