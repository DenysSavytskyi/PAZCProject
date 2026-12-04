package sk.upjs.ics.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import sk.upjs.ics.config.I18n;
import sk.upjs.ics.dao.DaoFactory;
import sk.upjs.ics.exception.BadRequestException;
import sk.upjs.ics.service.AuthService;
import sk.upjs.ics.ui.SceneManager;

public final class LoginController {

    @FXML
    private Label titleLabel;
    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private PasswordField confirmPasswordField;
    @FXML
    private Label errorLabel;
    @FXML
    private Button submitButton;
    @FXML
    private Button toggleModeButton;

    private AuthService authService;
    private boolean registerMode;

    @FXML
    private void initialize() {
        hideError();
        setRegisterMode(false);
    }

    @FXML
    private void onToggleMode() {
        setRegisterMode(!registerMode);
        hideError();
    }

    @FXML
    private void onSubmit() {
        String username = usernameField.getText();
        String password = passwordField.getText();
        String confirmation = confirmPasswordField.getText();
        if (isBlank(username) || isBlank(password) || (registerMode && isBlank(confirmation))) {
            showError("login.error.empty");
            return;
        }

        try {
            if (authService == null) {
                authService = new AuthService(DaoFactory.INSTANCE.getUserDao());
            }
            if (registerMode) {
                authService.register(username, password, confirmation);
            } else {
                authService.login(username, password);
            }
            SceneManager.showAlgorithms();
        } catch (BadRequestException e) {
            showError(e.messageKey() == null ? "login.error.invalid" : e.messageKey());
        }
    }

    private void setRegisterMode(boolean enabled) {
        registerMode = enabled;
        confirmPasswordField.setVisible(enabled);
        confirmPasswordField.setManaged(enabled);
        titleLabel.setText(I18n.get(enabled ? "login.title.register" : "login.title.signIn"));
        submitButton.setText(I18n.get(enabled ? "login.register" : "login.signIn"));
        toggleModeButton.setText(I18n.get(enabled ? "login.haveAccount" : "login.noAccount"));
    }

    private void showError(String messageKey) {
        errorLabel.setText(I18n.get(messageKey));
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    private void hideError() {
        errorLabel.setText("");
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
