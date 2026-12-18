package io.github.sachintha_madubashana.retech.retechrepairmanagement.manager;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.DialogData;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.AlertDialog;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.ContentDialog;
import javafx.scene.Node;
import javafx.scene.effect.BoxBlur;
import javafx.stage.Window;

public class DialogManager {
    private final Node root;

    public DialogManager(Node rootNode) {
        this.root = rootNode;
    }

    public boolean showDialog(DialogData dialogData) {
        Window window = null;
        if (root != null && root.getScene() != null) {
            window = root.getScene().getWindow();
        }

        AlertDialog dialog = new AlertDialog(window, dialogData);
        BoxBlur blurEffect = new BoxBlur(5, 5, 3);
        if (root != null) {
            root.setEffect(blurEffect);
        }
        try {
            return dialog.showAndWait();
        } finally {
            if (root != null) {
                root.setEffect(null);
            }
        }
    }

    public void showContentDialog(Node content) {
        Window window = null;
        if (root != null && root.getScene() != null) {
            window = root.getScene().getWindow();
        }

        ContentDialog dialog = new ContentDialog(window, content);
        if (root != null) {
            root.setEffect(new BoxBlur(5, 5, 3));
        }
        try {
            dialog.showAndWait();
        } finally {
            if (root != null) {
                root.setEffect(null);
            }
        }
    }

}
