package sk.upjs.ics.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import sk.upjs.ics.config.I18n;
import sk.upjs.ics.config.Language;
import sk.upjs.ics.config.ThemeManager;
import sk.upjs.ics.ui.SceneManager;

/** Language selector + light/dark button. Shared by navbar.fxml and login.fxml. */
public class PrefsBarController {

    @FXML private ComboBox<Language> languageCombo;
    @FXML private Button themeButton;

    @FXML
    private void initialize() {
        languageCombo.getItems().setAll(Language.values());
        languageCombo.setValue(I18n.language());             // set BEFORE adding the listener
        languageCombo.valueProperty().addListener((observable, oldLanguage, newLanguage) -> {
            if (newLanguage != null && newLanguage != I18n.language()) {
                I18n.setLanguage(newLanguage);
                Platform.runLater(SceneManager::reload);       // rebuild the window with the new texts
            }
        });
        updateThemeButton();
    }

    @FXML
    private void onToggleTheme() {
        ThemeManager.toggle();
        SceneManager.applyTheme();
        updateThemeButton();
    }

    private void updateThemeButton() {
        themeButton.setText(ThemeManager.current() == ThemeManager.Theme.LIGHT ? "☾" : "☀");
    }
}
