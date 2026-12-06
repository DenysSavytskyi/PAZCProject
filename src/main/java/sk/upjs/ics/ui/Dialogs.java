package sk.upjs.ics.ui;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import sk.upjs.ics.config.I18n;
import sk.upjs.ics.config.ThemeManager;
import sk.upjs.ics.entity.Achievement;
import sk.upjs.ics.exception.BadRequestException;

import java.util.List;

public final class Dialogs {

    private Dialogs() {
    }

    public static void info(String title, String message) {
        show(Alert.AlertType.INFORMATION, title, message);
    }

    public static void error(String message) {
        show(Alert.AlertType.ERROR, I18n.get("dialog.error"), message);
    }

    public static boolean confirm(String message) {
        Alert alert = create(Alert.AlertType.CONFIRMATION, I18n.get("dialog.confirm"), message);
        return alert.showAndWait().filter(button -> button == ButtonType.OK).isPresent();
    }

    public static void achievementsUnlocked(List<Achievement> achievements) {
        if (achievements == null || achievements.isEmpty()) {
            return;
        }
        StringBuilder text = new StringBuilder();
        for (Achievement a : achievements) {
            text.append(I18n.get("challenge.achievement.unlocked", a.name())).append('\n');
        }
        show(Alert.AlertType.INFORMATION, I18n.get("dialog.info"), text.toString().strip());
    }

    /** The text to show for an exception: the translated messageKey when there is one. */
    public static String messageOf(RuntimeException e) {
        if (e instanceof BadRequestException bad && bad.messageKey() != null) {
            return I18n.get(bad.messageKey());
        }
        return e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
    }

    private static void show(Alert.AlertType type, String title, String message) {
        create(type, title, message).showAndWait();
    }

    private static Alert create(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        ThemeManager.style(alert.getDialogPane());          // dialogs do not inherit the scene's stylesheets
        if (SceneManager.stage() != null) {
            alert.initOwner(SceneManager.stage());
        }
        return alert;
    }
}
