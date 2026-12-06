package sk.upjs.ics.ui;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import sk.upjs.ics.config.I18n;
import sk.upjs.ics.config.ThemeManager;
import sk.upjs.ics.controller.*;
import sk.upjs.ics.entity.Algorithm;
import sk.upjs.ics.entity.Challenge;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.function.Consumer;

/**
 * Switches the windows (scenes) of the application. Every window is a separate FXML + Scene;
 * the size of the previous scene is kept. The window that is left gets onClose() if it is Disposable.
 */
public final class SceneManager {

    private static final double DEFAULT_WIDTH = 1100;
    private static final double DEFAULT_HEIGHT = 720;

    private static Stage stage;
    private static Object currentController;
    private static Runnable reloadAction;

    private SceneManager() {
    }

    public static void init(Stage primaryStage) {
        stage = primaryStage;
        stage.setTitle(I18n.get("app.title"));
        stage.setMinWidth(960);
        stage.setMinHeight(640);
        stage.setOnCloseRequest(event -> closeCurrent());    // an open challenge is saved as unfinished
    }

    public static Stage stage() {
        return stage;
    }

    // ------------------------------------------------------------------ windows
    public static void showLogin() {
        SceneManager.<LoginController>show("login", null, SceneManager::showLogin);
    }

    public static void showAlgorithms() {
        SceneManager.<AlgorithmsController>show("algorithms", null, SceneManager::showAlgorithms);
    }

    public static void showLesson(Algorithm algorithm) {
        SceneManager.<LessonController>show("lesson", c -> c.init(algorithm), () -> showLesson(algorithm));
    }

    public static void showChallenges(Algorithm algorithm) {
        SceneManager.<ChallengesController>show("challenges", c -> c.init(algorithm), () -> showChallenges(algorithm));
    }

    /** The challenge window has no language switch, so reload is never triggered there (no extra attempt is created). */
    public static void showChallenge(Challenge challenge) {
        SceneManager.<ChallengeController>show("challenge", c -> c.init(challenge), null);
    }

    public static void showAttempts() {
        SceneManager.<AttemptsController>show("attempts", null, SceneManager::showAttempts);
    }

    public static void showAchievements() {
        SceneManager.<AchievementsController>show("achievements", null, SceneManager::showAchievements);
    }

    public static void showAdmin() {
        SceneManager.<AdminController>show("admin", null, SceneManager::showAdmin);
    }

    // ------------------------------------------------------------------ language / theme
    /** Rebuilds the current window with the current language (called after the language was changed). */
    public static void reload() {
        if (reloadAction != null) {
            reloadAction.run();
        }
    }

    /** Applies the current theme to the visible scene without rebuilding it. */
    public static void applyTheme() {
        if (stage != null && stage.getScene() != null) {
            ThemeManager.apply(stage.getScene());
        }
    }

    // ------------------------------------------------------------------ internals
    private static <T> void show(String fxmlName, Consumer<T> initController, Runnable reload) {
        closeCurrent();
        try {
            FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource("/fxml/" + fxmlName + ".fxml"), I18n.bundle());
            Parent root = loader.load();
            double width = stage.getScene() == null ? DEFAULT_WIDTH : stage.getScene().getWidth();
            double height = stage.getScene() == null ? DEFAULT_HEIGHT : stage.getScene().getHeight();
            Scene scene = new Scene(root, width, height);
            ThemeManager.apply(scene);
            stage.setTitle(I18n.get("app.title"));
            stage.setScene(scene);
            T controller = loader.getController();
            currentController = controller;
            reloadAction = reload;
            if (initController != null) {
                initController.accept(controller);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot load window " + fxmlName, e);
        }
    }

    private static void closeCurrent() {
        Object controller = currentController;
        currentController = null;
        if (controller instanceof Disposable disposable) {
            disposable.onClose();
        }
    }
}
