package sk.upjs.ics.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import sk.upjs.ics.config.I18n;
import sk.upjs.ics.config.Language;
import sk.upjs.ics.config.ThemeManager;
import sk.upjs.ics.ui.SceneManager;

public final class PrefsBarController {

    @FXML
    private ComboBox<Language> languageCombo;
    @FXML
    private Button themeButton;

    @FXML
    private void initialize() {
        languageCombo.getItems().setAll(Language.values());
        languageCombo.setValue(I18n.language());
        languageCombo.valueProperty().addListener((observable, oldLanguage, newLanguage) -> {
            if (newLanguage != null && newLanguage != oldLanguage) {
                I18n.setLanguage(newLanguage);
                SceneManager.reload();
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
        themeButton.setText(ThemeManager.theme() == ThemeManager.Theme.LIGHT ? "☾" : "☀");
    }
}
