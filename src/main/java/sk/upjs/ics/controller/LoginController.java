package sk.upjs.ics.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import sk.upjs.ics.config.I18n;
import sk.upjs.ics.exception.BadRequestException;
import sk.upjs.ics.service.AuthService;
import sk.upjs.ics.ui.SceneManager;
import sk.upjs.ics.ui.UiUtils;

public class LoginController {

    @FXML private Label titleLabel;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Label errorLabel;
    @FXML private Button submitButton;
    @FXML private Button toggleModeButton;

    private boolean registerMode = false;

    @FXML
    private void onToggleMode() {
        registerMode = !registerMode;
        UiUtils.setShown(confirmPasswordField, registerMode);
        UiUtils.hideMessage(errorLabel);
        titleLabel.setText(I18n.get(registerMode ? "login.title.register" : "login.title.signIn"));
        submitButton.setText(I18n.get(registerMode ? "login.register" : "login.signIn"));
        toggleModeButton.setText(I18n.get(registerMode ? "login.haveAccount" : "login.noAccount"));
    }

    @FXML
    private void onSubmit() {
        UiUtils.hideMessage(errorLabel);
        try {
            AuthService auth = AuthService.create();
            if (registerMode) {
                auth.register(usernameField.getText(), passwordField.getText(), confirmPasswordField.getText());
            } else {
                auth.login(usernameField.getText(), passwordField.getText());
            }
            SceneManager.showAlgorithms();
        } catch (BadRequestException e) {
            UiUtils.showMessage(errorLabel, e.messageKey() != null ? I18n.get(e.messageKey()) : e.getMessage(), true);
        } catch (RuntimeException e) {
            // typically: the database is not running or the connection settings are wrong
            UiUtils.showMessage(errorLabel, I18n.get("login.error.database"), true);
        }
    }
}
