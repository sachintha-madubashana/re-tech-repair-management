package io.github.sachintha_madubashana.retech.retechrepairmanagement.controller;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.common.result.Result;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.DialogData;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.User;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.navigation.WindowManager;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.service.AppServices;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.AlertDialog;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.AlertMessage;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.InputField;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.LoadingButton;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;
import lombok.extern.slf4j.Slf4j;
import org.kordamp.ikonli.feather.Feather;
import org.kordamp.ikonli.javafx.FontIcon;

@Slf4j
public class LoginController {
    @FXML
    private Button closeBtn;
    @FXML
    private LoadingButton loginBtn;
    @FXML
    private Button clearBtn;
    @FXML
    private InputField usernameField;
    @FXML
    private InputField passwordField;
    @FXML
    private VBox errorContainer;

    @FXML
    private void initialize() {
        usernameField.setOnKeyPressed(this::focusPasswordField);
        passwordField.setOnKeyPressed(this::handleRootKeyPressed);

        FontIcon icon = new FontIcon(Feather.X);
        icon.setIconSize(16);
        icon.getStyleClass().add("close-icon");
        closeBtn.setGraphic(icon);

        closeBtn.setOnAction(event -> onCloseButtonClick());
        loginBtn.setOnAction(event -> onLoginButtonClick());
        clearBtn.setOnAction(event -> onClearButtonClick());
    }

    private void onCloseButtonClick() {
        Platform.exit();
    }

    private void onLoginButtonClick() {
        if (loginBtn.isLoading()) {
            return;
        }

        User credential = new User(usernameField.getInputValue(), passwordField.getInputValue());
        loginBtn.setLoading(true);

        Task<Result<User>> authenticationTask = new Task<>() {
            @Override
            protected Result<User> call() {
                return AppServices.getInstance().getAuthenticationService().authenticate(credential);
            }
        };

        authenticationTask.setOnSucceeded(event -> {
            try {
                Result<User> result = authenticationTask.getValue();
                if (result.isSuccess()) {
                    Stage stage = (Stage) loginBtn.getScene().getWindow();
                    stage.close();
                    new WindowManager().openMainStage();
                } else {
                    showError(result);
                }
            } catch (Exception exception) {
                log.error("Failed to complete login or open the main window.", exception);
                showLoginFailure(exception);
            } finally {
                loginBtn.setLoading(false);
            }
        });

        authenticationTask.setOnFailed(event -> {
            loginBtn.setLoading(false);
            Throwable exception = authenticationTask.getException();
            log.error("Login authentication task failed.", exception);
            showLoginFailure(exception);
        });

        authenticationTask.setOnCancelled(event -> loginBtn.setLoading(false));

        try {
            Thread authenticationThread = new Thread(authenticationTask, "login-authentication");
            authenticationThread.start();
        } catch (RuntimeException exception) {
            loginBtn.setLoading(false);
            log.error("Failed to start login authentication.", exception);
            showLoginFailure(exception);
        }
    }

    private void showLoginFailure(Throwable failure) {
        DialogData dialogData = new DialogData(
                AlertDialog.Type.DESTRUCTIVE,
                "Login Failed",
                failure == null || failure.getMessage() == null
                        ? "An unexpected error occurred."
                        : failure.getMessage(),
                new FontIcon(Feather.ALERT_CIRCLE),
                "OK",
                null,
                null,
                null
        );
        AlertDialog alertDialog = new AlertDialog(loginBtn.getScene().getWindow(), dialogData);
        alertDialog.showAndWait();
    }

    private void focusPasswordField(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            passwordField.requestFocus();
            event.consume();
        }
    }

    private void handleRootKeyPressed(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            if (!loginBtn.isLoading()) {
                onLoginButtonClick();
            }
            event.consume();
        }
    }

    private void onClearButtonClick() {
        usernameField.clear();
        passwordField.clear();
    }

    private void showError(Result<User> result) {
        errorContainer.setVisible(true);
        errorContainer.getChildren().clear();
        AlertMessage alertMessage = new AlertMessage(result);
        alertMessage.showIn(errorContainer, Duration.seconds(10));
    }
}
