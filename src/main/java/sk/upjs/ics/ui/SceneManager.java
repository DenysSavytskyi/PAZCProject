package sk.upjs.ics.ui;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import sk.upjs.ics.config.I18n;
import sk.upjs.ics.config.ThemeManager;

import java.io.IOException;

public final class SceneManager {

    private static Stage stage;
    private static String currentView;

    private SceneManager() {
    }

    public static void init(Stage primaryStage) {
        stage = primaryStage;
        stage.setMinWidth(960);
        stage.setMinHeight(640);
        stage.setTitle(I18n.get("app.title"));
    }

    public static void showLogin() {
        show("login");
    }

    public static void showAlgorithms() {
        show("algorithms");
    }

    public static void reload() {
        if (currentView != null) {
            show(currentView);
        }
    }

    public static void applyTheme() {
        if (stage != null && stage.getScene() != null) {
            ThemeManager.apply(stage.getScene());
        }
    }

    private static void show(String viewName) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    SceneManager.class.getResource("/fxml/" + viewName + ".fxml"),
                    I18n.bundle());
            Parent root = loader.load();
            double width = stage.getScene() == null ? 1100 : stage.getScene().getWidth();
            double height = stage.getScene() == null ? 720 : stage.getScene().getHeight();
            Scene scene = new Scene(root, width, height);
            ThemeManager.apply(scene);
            stage.setScene(scene);
            stage.setTitle(I18n.get("app.title"));
            currentView = viewName;
        } catch (IOException e) {
            throw new IllegalStateException("Unable to load " + viewName + " view", e);
        }
    }
}
