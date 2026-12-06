package sk.upjs.ics.ui;

import javafx.scene.control.Label;
import sk.upjs.ics.config.I18n;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;

public final class UiUtils {

    private UiUtils() {
    }

    /** 3 -> ★★★☆☆ */
    public static String stars(Integer level) {
        int n = level == null ? 0 : Math.max(0, Math.min(5, level));
        return "★".repeat(n) + "☆".repeat(5 - n);
    }

    /** 125 -> 02:05 */
    public static String formatTime(Integer seconds) {
        int s = seconds == null ? 0 : Math.max(0, seconds);
        return String.format("%02d:%02d", s / 60, s % 60);
    }

    public static String formatDate(OffsetDateTime dateTime) {
        if (dateTime == null) {
            return "";
        }
        return DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
                .withLocale(I18n.language().locale())
                .withZone(ZoneId.systemDefault())
                .format(dateTime);
    }

    public static String formatDay(OffsetDateTime dateTime) {
        if (dateTime == null) {
            return "";
        }
        return DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
                .withLocale(I18n.language().locale())
                .withZone(ZoneId.systemDefault())
                .format(dateTime);
    }

    /** Shows a message in a Label that is hidden by default (visible=false, managed=false in the FXML). */
    public static void showMessage(Label label, String text, boolean error) {
        label.setText(text);
        label.getStyleClass().removeAll("error-label", "success-label");
        label.getStyleClass().add(error ? "error-label" : "success-label");
        label.setVisible(true);
        label.setManaged(true);
    }

    public static void hideMessage(Label label) {
        label.setVisible(false);
        label.setManaged(false);
    }

    /** Hides/shows a node completely (it also stops taking space in the layout). */
    public static void setShown(javafx.scene.Node node, boolean shown) {
        node.setVisible(shown);
        node.setManaged(shown);
    }
}
